/*
 * LitWarps
 * Copyright (C) 2026 Litzux Creations
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.litzux.litwarps.animacion;

import com.litzux.litwarps.configuracion.ConfiguracionDelTexturePack;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class GeneradorDeTexturePack {

    public record ResultadoDeGeneracion(Path archivo, String sha1, boolean regenerado) {
    }

    private static final int LADO_MAXIMO_DEL_GLIFO = 256;
    private static final int ALTURA_DEL_MENU_EN_GUI = 222;
    private static final int ALTURA_DE_LA_ETIQUETA_EN_GUI = 13;
    private static final int ANCHO_DEL_MENU_EN_GUI = 176;
    private static final int MARGEN_IZQUIERDO_DE_LA_ETIQUETA = 8;
    private static final int PRIMER_CARACTER_DE_FOTOGRAMA = 0xE001;
    private static final LocalDateTime FECHA_FIJA = LocalDateTime.of(2020, 1, 1, 0, 0);
    private static final String VERSION_DEL_FORMATO = "7";

    private final LectorDeGif lectorDeGif = new LectorDeGif();

    public ResultadoDeGeneracion generar(List<EntradaDeAnimacion> entradas, ConfiguracionDelTexturePack configuracion,
                                         Path carpeta) throws IOException {
        Files.createDirectories(carpeta);
        Path archivoZip = carpeta.resolve("litwarps-pack.zip");
        Path archivoDeClave = carpeta.resolve("litwarps-pack.key");
        Path archivoDeSha1 = carpeta.resolve("litwarps-pack.sha1");
        List<EntradaDeAnimacion> ordenadas = entradas.stream()
                .sorted(Comparator.comparing(entrada -> entrada.animacion().idDeRecurso()))
                .toList();
        String clave = calcularClave(ordenadas, configuracion);

        if (Files.exists(archivoZip) && Files.exists(archivoDeClave) && Files.exists(archivoDeSha1)
                && clave.equals(Files.readString(archivoDeClave).trim())) {
            return new ResultadoDeGeneracion(archivoZip, Files.readString(archivoDeSha1).trim(), false);
        }
        escribirZip(ordenadas, configuracion, archivoZip);
        String sha1 = sha1DelArchivo(archivoZip);
        Files.writeString(archivoDeSha1, sha1);
        Files.writeString(archivoDeClave, clave);
        return new ResultadoDeGeneracion(archivoZip, sha1, true);
    }

    private void escribirZip(List<EntradaDeAnimacion> entradas, ConfiguracionDelTexturePack configuracion,
                             Path archivoZip) throws IOException {
        Path temporal = archivoZip.resolveSibling(archivoZip.getFileName() + ".tmp");
        try (ZipOutputStream salida = new ZipOutputStream(Files.newOutputStream(temporal))) {
            agregarEntrada(salida, "pack.mcmeta", textoDeMcmeta(configuracion).getBytes(StandardCharsets.UTF_8));
            agregarEntrada(salida, "pack.png", leerIcono());
            if (configuracion.shaderDePantallaCompleta()) {
                escribirShadersDePantallaCompleta(salida);
            }
            if (configuracion.ocultarResaltadoDeSlots()) {
                escribirResaltadoTransparente(salida);
            }
            for (EntradaDeAnimacion entrada : entradas) {
                escribirAnimacion(salida, entrada, configuracion);
            }
        }
        try {
            Files.move(temporal, archivoZip, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException noSoportado) {
            Files.move(temporal, archivoZip, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void escribirAnimacion(ZipOutputStream salida, EntradaDeAnimacion entrada,
                                   ConfiguracionDelTexturePack configuracion) throws IOException {
        Animacion animacion = entrada.animacion();
        String id = animacion.idDeRecurso();
        int[] dimensionesDelGlifo = new int[2];

        lectorDeGif.recorrerFotogramas(entrada.contenidoDelGif(), (indice, lienzo) -> {
            if (indice == 0) {
                dimensionesDelGlifo[0] = lienzo.getWidth();
                dimensionesDelGlifo[1] = lienzo.getHeight();
                agregarEntrada(salida, rutaDeFuente(id), textoDeFuente(animacion, lienzo.getWidth(), lienzo.getHeight(), configuracion)
                        .getBytes(StandardCharsets.UTF_8));
            }
            escribirTexturaDeGlifo(salida, id, indice, lienzo, configuracion);
        });
    }

    private void escribirTexturaDeGlifo(ZipOutputStream salida, String id, int indice, BufferedImage lienzo,
                                        ConfiguracionDelTexturePack configuracion) throws IOException {
        int[] tamano = ajustarAlLadoMaximo(lienzo.getWidth(), lienzo.getHeight(), LADO_MAXIMO_DEL_GLIFO);
        BufferedImage imagen = escalar(lienzo, tamano[0], tamano[1], configuracion.escaladoPixelado());
        agregarEntrada(salida, "assets/litwarps/textures/anim/" + id + "/f" + indice + ".png", codificarPng(imagen));
    }

    private String rutaDeFuente(String id) {
        return "assets/litwarps/font/" + id + ".json";
    }

    private String textoDeFuente(Animacion animacion, int anchoOriginal, int altoOriginal,
                                 ConfiguracionDelTexturePack configuracion) {
        int anchoEnGui = configuracion.anchoDelMenuEnGui();
        int altoEnGui = Math.max(1, Math.round((float) anchoEnGui * altoOriginal / anchoOriginal));
        int ascenso = altoEnGui / 2 - (ALTURA_DEL_MENU_EN_GUI / 2 - ALTURA_DE_LA_ETIQUETA_EN_GUI);
        double desplazamiento = (ANCHO_DEL_MENU_EN_GUI / 2.0 - MARGEN_IZQUIERDO_DE_LA_ETIQUETA) - anchoEnGui / 2.0;

        StringBuilder json = new StringBuilder("{\"providers\":[");
        json.append("{\"type\":\"space\",\"advances\":{\"\\ue000\":")
                .append(String.format(Locale.ROOT, "%.1f", desplazamiento))
                .append(",\"\\uf8ff\":").append(String.format(Locale.ROOT, "%.1f", -(desplazamiento + anchoEnGui + 1)))
                .append("}}");
        for (int indice = 0; indice < animacion.cantidadDeFotogramas(); indice++) {
            json.append(",{\"type\":\"bitmap\",\"file\":\"litwarps:anim/").append(animacion.idDeRecurso())
                    .append("/f").append(indice).append(".png\",\"ascent\":").append(ascenso)
                    .append(",\"height\":").append(altoEnGui)
                    .append(",\"chars\":[\"\\u").append(String.format("%04x", PRIMER_CARACTER_DE_FOTOGRAMA + indice))
                    .append("\"]}");
        }
        return json.append("]}").toString();
    }

    private record FamiliaDeShader(String carpeta, String archivo, boolean tieneJson, int formatoMinimo, int formatoMaximo) {
        String directorioDeVariante() {
            return "litwarps_" + carpeta;
        }
    }

    private static final int FORMATO_MINIMO_SOPORTADO = 15;
    private static final int FORMATO_MAXIMO_SOPORTADO = 999;
    private static final List<FamiliaDeShader> FAMILIAS_DE_SHADER = List.of(
            new FamiliaDeShader("mc1_20", "rendertype_text.vsh", true, 15, 31),
            new FamiliaDeShader("mc1_20_5", "rendertype_text.vsh", true, 32, 41),
            new FamiliaDeShader("mc1_21_2", "rendertype_text.vsh", true, 42, 54),
            new FamiliaDeShader("mc1_21_5", "rendertype_text.vsh", false, 55, 62),
            new FamiliaDeShader("mc1_21_6", "rendertype_text.vsh", false, 63, 68),
            new FamiliaDeShader("mc1_21_9", "rendertype_text.vsh", false, 69, 79),
            new FamiliaDeShader("mc26_1", "rendertype_text.vsh", false, 80, 87),
            new FamiliaDeShader("mc26_2", "text.vsh", false, 88, 96),
            new FamiliaDeShader("mc26_3", "text.vsh", false, 97, FORMATO_MAXIMO_SOPORTADO));

    private void escribirShadersDePantallaCompleta(ZipOutputStream salida) throws IOException {
        for (FamiliaDeShader familia : FAMILIAS_DE_SHADER) {
            String base = familia.directorioDeVariante() + "/assets/minecraft/shaders/core/";
            agregarEntrada(salida, base + familia.archivo(), leerRecurso(familia, familia.archivo()));
            if (familia.tieneJson()) {
                agregarEntrada(salida, base + "rendertype_text.json", leerRecurso(familia, "rendertype_text.json"));
            }
        }
    }

    private byte[] leerIcono() throws IOException {
        try (var flujo = GeneradorDeTexturePack.class.getResourceAsStream("/pack.png")) {
            if (flujo == null) {
                throw new IOException("Falta el icono incluido /pack.png");
            }
            return flujo.readAllBytes();
        }
    }

    private byte[] leerRecurso(FamiliaDeShader familia, String archivo) throws IOException {
        String recurso = "/shaders/" + familia.carpeta() + "/" + archivo;
        try (var flujo = GeneradorDeTexturePack.class.getResourceAsStream(recurso)) {
            if (flujo == null) {
                throw new IOException("Falta el shader incluido " + recurso);
            }
            return flujo.readAllBytes();
        }
    }

    private void escribirResaltadoTransparente(ZipOutputStream salida) throws IOException {
        byte[] transparente = codificarPng(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB));
        for (String nombre : List.of("slot_highlight_back", "slot_highlight_front")) {
            agregarEntrada(salida, "assets/minecraft/textures/gui/sprites/container/" + nombre + ".png", transparente);
        }
    }

    private String textoDeMcmeta(ConfiguracionDelTexturePack configuracion) {
        StringBuilder json = new StringBuilder("{\"pack\":{\"description\":\"LitWarps by Litzux Creations\"")
                .append(",\"pack_format\":").append(FORMATO_MINIMO_SOPORTADO)
                .append(",\"supported_formats\":{\"min_inclusive\":").append(FORMATO_MINIMO_SOPORTADO)
                .append(",\"max_inclusive\":").append(FORMATO_MAXIMO_SOPORTADO).append("}")
                .append(",\"min_format\":").append(FORMATO_MINIMO_SOPORTADO)
                .append(",\"max_format\":").append(FORMATO_MAXIMO_SOPORTADO).append("}");
        if (configuracion.shaderDePantallaCompleta()) {
            json.append(",\"overlays\":{\"entries\":[");
            for (int indice = 0; indice < FAMILIAS_DE_SHADER.size(); indice++) {
                FamiliaDeShader familia = FAMILIAS_DE_SHADER.get(indice);
                json.append(indice == 0 ? "" : ",")
                        .append("{\"formats\":{\"min_inclusive\":").append(familia.formatoMinimo())
                        .append(",\"max_inclusive\":").append(familia.formatoMaximo()).append("}")
                        .append(",\"min_format\":").append(familia.formatoMinimo())
                        .append(",\"max_format\":").append(familia.formatoMaximo())
                        .append(",\"directory\":\"").append(familia.directorioDeVariante()).append("\"}");
            }
            json.append("]}");
        }
        return json.append("}").toString();
    }

    private int[] ajustarAlLadoMaximo(int ancho, int alto, int ladoMaximo) {
        int lado = Math.max(ancho, alto);
        if (lado <= ladoMaximo) {
            return new int[]{ancho, alto};
        }
        double factor = (double) ladoMaximo / lado;
        return new int[]{Math.max(1, (int) Math.round(ancho * factor)), Math.max(1, (int) Math.round(alto * factor))};
    }

    private BufferedImage escalar(BufferedImage origen, int ancho, int alto, boolean pixelado) {
        if (origen.getWidth() == ancho && origen.getHeight() == alto) {
            return origen;
        }
        return pixelado ? escalarSinSuavizar(origen, ancho, alto) : escalarSuavizando(origen, ancho, alto);
    }

    private BufferedImage escalarSinSuavizar(BufferedImage origen, int ancho, int alto) {
        BufferedImage destino = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D grafico = destino.createGraphics();
        grafico.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        grafico.drawImage(origen, 0, 0, ancho, alto, null);
        grafico.dispose();
        return destino;
    }

    private BufferedImage escalarSuavizando(BufferedImage origen, int ancho, int alto) {
        BufferedImage actual = origen;
        int anchoActual = origen.getWidth();
        int altoActual = origen.getHeight();
        while (anchoActual > ancho || altoActual > alto) {
            anchoActual = Math.max(ancho, anchoActual / 2);
            altoActual = Math.max(alto, altoActual / 2);
            actual = redimensionarBilineal(actual, anchoActual, altoActual);
        }
        return actual;
    }

    private BufferedImage redimensionarBilineal(BufferedImage origen, int ancho, int alto) {
        BufferedImage destino = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D grafico = destino.createGraphics();
        grafico.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        grafico.drawImage(origen, 0, 0, ancho, alto, null);
        grafico.dispose();
        return destino;
    }

    private byte[] codificarPng(BufferedImage imagen) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(imagen, "png", bytes);
        return bytes.toByteArray();
    }

    private void agregarEntrada(ZipOutputStream salida, String ruta, byte[] contenido) throws IOException {
        ZipEntry entrada = new ZipEntry(ruta);
        entrada.setTimeLocal(FECHA_FIJA);
        salida.putNextEntry(entrada);
        salida.write(contenido);
        salida.closeEntry();
    }

    private String calcularClave(List<EntradaDeAnimacion> entradas, ConfiguracionDelTexturePack configuracion) {
        MessageDigest resumen = crearResumen();
        resumen.update((VERSION_DEL_FORMATO + configuracion).getBytes(StandardCharsets.UTF_8));
        for (EntradaDeAnimacion entrada : entradas) {
            resumen.update(entrada.animacion().idDeRecurso().getBytes(StandardCharsets.UTF_8));
            resumen.update(entrada.contenidoDelGif());
        }
        return HexFormat.of().formatHex(resumen.digest());
    }

    private String sha1DelArchivo(Path archivo) throws IOException {
        return HexFormat.of().formatHex(crearResumen().digest(Files.readAllBytes(archivo)));
    }

    private MessageDigest crearResumen() {
        try {
            return MessageDigest.getInstance("SHA-1");
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA-1 no disponible", error);
        }
    }
}
