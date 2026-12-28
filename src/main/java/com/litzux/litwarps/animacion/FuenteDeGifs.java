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

import com.litzux.litwarps.modelo.AjustesDeAnimacion;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Stream;

public final class FuenteDeGifs {

    private static final String CARPETA_EN_JAR = "/animaciones/";
    private static final String GIF_INCLUIDO = "fenix-warp-transition.gif";
    private static final long TAMANO_MAXIMO_EN_BYTES = 16L * 1024 * 1024;

    private final Path carpetaDelUsuario;

    public FuenteDeGifs(Path carpetaDelUsuario) {
        this.carpetaDelUsuario = carpetaDelUsuario;
    }

    public Optional<byte[]> leer(String nombre) throws IOException {
        if (!AjustesDeAnimacion.esNombreValido(nombre)) {
            return Optional.empty();
        }
        Path archivo = carpetaDelUsuario.resolve(nombre).normalize();
        if (archivo.startsWith(carpetaDelUsuario) && Files.isRegularFile(archivo)) {
            return Optional.of(leerArchivoAcotado(archivo));
        }
        return leerIncluidoEnElJar(nombre);
    }

    public List<String> nombresDisponibles() {
        TreeSet<String> nombres = new TreeSet<>();
        nombres.add(GIF_INCLUIDO);
        if (Files.isDirectory(carpetaDelUsuario)) {
            try (Stream<Path> archivos = Files.list(carpetaDelUsuario)) {
                archivos.map(ruta -> ruta.getFileName().toString())
                        .filter(nombre -> nombre.toLowerCase(Locale.ROOT).endsWith(".gif"))
                        .filter(AjustesDeAnimacion::esNombreValido)
                        .forEach(nombres::add);
            } catch (IOException error) {
                return new ArrayList<>(nombres);
            }
        }
        return new ArrayList<>(nombres);
    }

    private byte[] leerArchivoAcotado(Path archivo) throws IOException {
        if (Files.size(archivo) > TAMANO_MAXIMO_EN_BYTES) {
            throw new IOException("El GIF supera el maximo de 16 MB: " + archivo.getFileName());
        }
        return Files.readAllBytes(archivo);
    }

    private Optional<byte[]> leerIncluidoEnElJar(String nombre) throws IOException {
        if (!nombre.equals(GIF_INCLUIDO)) {
            return Optional.empty();
        }
        try (InputStream flujo = FuenteDeGifs.class.getResourceAsStream(CARPETA_EN_JAR + nombre)) {
            return flujo == null ? Optional.empty() : Optional.of(flujo.readAllBytes());
        }
    }
}
