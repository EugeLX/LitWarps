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

import org.w3c.dom.Node;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class LectorDeGif {

    private static final String FORMATO_DE_METADATOS = "javax_imageio_gif_image_1.0";
    private static final String FORMATO_DE_METADATOS_DE_FLUJO = "javax_imageio_gif_stream_1.0";
    private static final long MAXIMO_DE_PIXELES = 4096L * 4096L;
    private static final int DURACION_MINIMA_EN_CENTESIMAS = 2;
    private static final int DURACION_POR_DEFECTO_EN_MS = 100;

    @FunctionalInterface
    public interface ReceptorDeFotograma {
        void recibir(int indice, BufferedImage lienzo) throws IOException;
    }

    private record DescriptorDeFotograma(int izquierda, int arriba, int duracionEnMs, String disposicion) {
    }

    public record MetadatosDeGif(List<Integer> duraciones, int ancho, int alto) {
    }

    public List<Integer> leerDuraciones(byte[] contenido) throws IOException {
        return leerMetadatos(contenido).duraciones();
    }

    public MetadatosDeGif leerMetadatos(byte[] contenido) throws IOException {
        return conLector(contenido, lector -> {
            int cantidad = lector.getNumImages(true);
            List<Integer> duraciones = new ArrayList<>(cantidad);
            for (int indice = 0; indice < cantidad; indice++) {
                duraciones.add(descriptorDe(lector.getImageMetadata(indice)).duracionEnMs());
            }
            int[] dimensiones = dimensionesDelLienzo(lector, lector.getWidth(0), lector.getHeight(0));
            return new MetadatosDeGif(List.copyOf(duraciones), dimensiones[0], dimensiones[1]);
        });
    }

    public void recorrerFotogramas(byte[] contenido, ReceptorDeFotograma receptor) throws IOException {
        conLector(contenido, lector -> {
            componerFotogramas(lector, receptor);
            return null;
        });
    }

    @FunctionalInterface
    private interface OperacionConLector<T> {
        T ejecutar(ImageReader lector) throws IOException;
    }

    private <T> T conLector(byte[] contenido, OperacionConLector<T> operacion) throws IOException {
        Iterator<ImageReader> lectores = ImageIO.getImageReadersByFormatName("gif");
        if (!lectores.hasNext()) {
            throw new IOException("No hay lector de GIF disponible en esta JVM");
        }
        ImageReader lector = lectores.next();
        try (ImageInputStream flujo = ImageIO.createImageInputStream(new ByteArrayInputStream(contenido))) {
            if (flujo == null) {
                throw new IOException("Contenido de GIF ilegible");
            }
            lector.setInput(flujo, false, false);
            return operacion.ejecutar(lector);
        } finally {
            lector.dispose();
        }
    }

    private void componerFotogramas(ImageReader lector, ReceptorDeFotograma receptor) throws IOException {
        int cantidad = lector.getNumImages(true);
        BufferedImage primero = lector.read(0);
        int[] dimensiones = dimensionesDelLienzo(lector, primero.getWidth(), primero.getHeight());
        if ((long) dimensiones[0] * dimensiones[1] > MAXIMO_DE_PIXELES) {
            throw new IOException("El GIF es demasiado grande");
        }
        BufferedImage lienzo = new BufferedImage(dimensiones[0], dimensiones[1], BufferedImage.TYPE_INT_ARGB);
        for (int indice = 0; indice < cantidad; indice++) {
            BufferedImage parche = indice == 0 ? primero : lector.read(indice);
            DescriptorDeFotograma descriptor = descriptorDe(lector.getImageMetadata(indice));
            BufferedImage copiaPrevia = descriptor.disposicion().equals("restoreToPrevious") ? copiar(lienzo) : null;
            dibujar(lienzo, parche, descriptor);
            receptor.recibir(indice, lienzo);
            aplicarDisposicion(lienzo, parche, descriptor, copiaPrevia);
        }
    }

    private void dibujar(BufferedImage lienzo, BufferedImage parche, DescriptorDeFotograma descriptor) {
        Graphics2D grafico = lienzo.createGraphics();
        grafico.drawImage(parche, descriptor.izquierda(), descriptor.arriba(), null);
        grafico.dispose();
    }

    private void aplicarDisposicion(BufferedImage lienzo, BufferedImage parche,
                                    DescriptorDeFotograma descriptor, BufferedImage copiaPrevia) {
        Graphics2D grafico = lienzo.createGraphics();
        grafico.setComposite(java.awt.AlphaComposite.Src);
        switch (descriptor.disposicion()) {
            case "restoreToBackgroundColor" ->
                    grafico.clearRect(descriptor.izquierda(), descriptor.arriba(), parche.getWidth(), parche.getHeight());
            case "restoreToPrevious" -> grafico.drawImage(copiaPrevia, 0, 0, null);
            default -> { }
        }
        grafico.dispose();
    }

    private BufferedImage copiar(BufferedImage origen) {
        BufferedImage copia = new BufferedImage(origen.getWidth(), origen.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D grafico = copia.createGraphics();
        grafico.drawImage(origen, 0, 0, null);
        grafico.dispose();
        return copia;
    }

    private int[] dimensionesDelLienzo(ImageReader lector, int anchoDelPrimero, int altoDelPrimero) throws IOException {
        IIOMetadata flujo = lector.getStreamMetadata();
        if (flujo != null) {
            Node descriptor = buscarNodo(flujo.getAsTree(FORMATO_DE_METADATOS_DE_FLUJO), "LogicalScreenDescriptor");
            if (descriptor != null) {
                int ancho = enteroDe(descriptor, "logicalScreenWidth", anchoDelPrimero);
                int alto = enteroDe(descriptor, "logicalScreenHeight", altoDelPrimero);
                return new int[]{Math.max(ancho, 1), Math.max(alto, 1)};
            }
        }
        return new int[]{anchoDelPrimero, altoDelPrimero};
    }

    private DescriptorDeFotograma descriptorDe(IIOMetadata metadatos) {
        Node raiz = metadatos.getAsTree(FORMATO_DE_METADATOS);
        Node imagen = buscarNodo(raiz, "ImageDescriptor");
        Node control = buscarNodo(raiz, "GraphicControlExtension");
        int izquierda = imagen == null ? 0 : enteroDe(imagen, "imageLeftPosition", 0);
        int arriba = imagen == null ? 0 : enteroDe(imagen, "imageTopPosition", 0);
        int centesimas = control == null ? 0 : enteroDe(control, "delayTime", 0);
        String disposicion = control == null ? "none" : textoDe(control, "disposalMethod", "none");
        return new DescriptorDeFotograma(izquierda, arriba, duracionEnMs(centesimas), disposicion);
    }

    private int duracionEnMs(int centesimas) {
        return centesimas < DURACION_MINIMA_EN_CENTESIMAS ? DURACION_POR_DEFECTO_EN_MS : centesimas * 10;
    }

    private Node buscarNodo(Node raiz, String nombre) {
        if (raiz instanceof IIOMetadataNode nodo) {
            return nodo.getElementsByTagName(nombre).item(0);
        }
        return null;
    }

    private int enteroDe(Node nodo, String atributo, int porDefecto) {
        try {
            return Integer.parseInt(textoDe(nodo, atributo, String.valueOf(porDefecto)));
        } catch (NumberFormatException error) {
            return porDefecto;
        }
    }

    private String textoDe(Node nodo, String atributo, String porDefecto) {
        Node valor = nodo.getAttributes().getNamedItem(atributo);
        return valor == null ? porDefecto : valor.getNodeValue();
    }
}
