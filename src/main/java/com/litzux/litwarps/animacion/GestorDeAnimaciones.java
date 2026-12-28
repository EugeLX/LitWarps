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

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class GestorDeAnimaciones {

    public record MedicionDeGif(String archivo, long duracionEnMs, int fotogramas) {
    }

    private final FuenteDeGifs fuente;
    private final ExecutorService ejecutor;
    private final Path carpetaDelPack;
    private final Logger registro;
    private final LectorDeGif lector = new LectorDeGif();
    private final GeneradorDeTexturePack generador = new GeneradorDeTexturePack();
    private volatile Map<String, Animacion> animaciones = Map.of();

    public GestorDeAnimaciones(FuenteDeGifs fuente, ExecutorService ejecutor, Path carpetaDelPack, Logger registro) {
        this.fuente = fuente;
        this.ejecutor = ejecutor;
        this.carpetaDelPack = carpetaDelPack;
        this.registro = registro;
    }

    public Optional<Animacion> obtener(String archivoGif) {
        return Optional.ofNullable(animaciones.get(archivoGif));
    }

    public FuenteDeGifs fuente() {
        return fuente;
    }

    public CompletableFuture<Void> preparar(Set<String> archivos, ConfiguracionDelTexturePack configuracion) {
        return CompletableFuture.runAsync(() -> prepararEnSegundoPlano(archivos, configuracion), ejecutor);
    }

    public CompletableFuture<Optional<MedicionDeGif>> medir(String archivo) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Optional<byte[]> contenido = fuente.leer(archivo);
                if (contenido.isEmpty()) {
                    return Optional.empty();
                }
                List<Integer> duraciones = lector.leerDuraciones(contenido.get());
                long total = duraciones.stream().mapToLong(Integer::longValue).sum();
                return Optional.of(new MedicionDeGif(archivo, total, duraciones.size()));
            } catch (IOException error) {
                registro.log(Level.WARNING, "No se pudo medir " + archivo, error);
                return Optional.empty();
            }
        }, ejecutor);
    }

    private void prepararEnSegundoPlano(Set<String> archivos, ConfiguracionDelTexturePack configuracion) {
        Map<String, Animacion> nuevas = new HashMap<>();
        List<EntradaDeAnimacion> entradas = new ArrayList<>();
        for (String archivo : archivos) {
            try {
                Optional<byte[]> contenido = fuente.leer(archivo);
                if (contenido.isEmpty()) {
                    registro.warning("No se encontro la animacion '" + archivo + "' (se teletransporta sin animacion).");
                    continue;
                }
                Animacion animacion = Animacion.crear(archivo, lector.leerMetadatos(contenido.get()));
                nuevas.put(archivo, animacion);
                entradas.add(new EntradaDeAnimacion(animacion, contenido.get()));
            } catch (IOException | RuntimeException error) {
                registro.log(Level.WARNING, "Animacion invalida '" + archivo + "': " + error.getMessage());
            }
        }
        animaciones = Map.copyOf(nuevas);
        if (configuracion.generar() && !entradas.isEmpty()) {
            generarTexturePack(entradas, configuracion);
        }
    }

    private void generarTexturePack(List<EntradaDeAnimacion> entradas, ConfiguracionDelTexturePack configuracion) {
        try {
            var resultado = generador.generar(entradas, configuracion, carpetaDelPack);
            registro.info((resultado.regenerado() ? "Texture pack generado: " : "Texture pack sin cambios: ")
                    + resultado.archivo() + " (SHA-1: " + resultado.sha1() + ")");
        } catch (IOException | RuntimeException error) {
            registro.log(Level.SEVERE, "No se pudo generar el texture pack", error);
        }
    }
}
