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
package com.litzux.litwarps.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class GuardadoAsincronoDeArchivo {

    private final Path destino;
    private final Supplier<String> generadorDeContenido;
    private final ExecutorService ejecutor;
    private final Logger registro;
    private final AtomicBoolean guardadoPendiente = new AtomicBoolean(false);

    public GuardadoAsincronoDeArchivo(Path destino, Supplier<String> generadorDeContenido,
                                      ExecutorService ejecutor, Logger registro) {
        this.destino = destino;
        this.generadorDeContenido = generadorDeContenido;
        this.ejecutor = ejecutor;
        this.registro = registro;
    }

    public void solicitar() {
        if (guardadoPendiente.compareAndSet(false, true)) {
            ejecutor.execute(this::guardarUltimaVersion);
        }
    }

    public void esperarPendientes() {
        try {
            ejecutor.submit(() -> { }).get(5, TimeUnit.SECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        } catch (Exception error) {
            registro.log(Level.WARNING, "No se pudo esperar el guardado pendiente de " + destino.getFileName(), error);
        }
    }

    private void guardarUltimaVersion() {
        guardadoPendiente.set(false);
        try {
            escribirDeFormaAtomica(generadorDeContenido.get());
        } catch (IOException | RuntimeException error) {
            registro.log(Level.SEVERE, "No se pudo guardar " + destino.getFileName(), error);
        }
    }

    private void escribirDeFormaAtomica(String contenido) throws IOException {
        Path temporal = destino.resolveSibling(destino.getFileName() + ".tmp");
        Files.writeString(temporal, contenido, StandardCharsets.UTF_8);
        try {
            Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException noSoportado) {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
