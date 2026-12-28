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

import com.litzux.litwarps.configuracion.ConfiguracionActual;
import com.litzux.litwarps.configuracion.ConfiguracionDelSpawn;
import com.litzux.litwarps.modelo.PosicionGuardada;
import com.litzux.litwarps.modelo.Spawn;
import com.litzux.litwarps.modelo.Warp;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.logging.Logger;

public final class RepositorioDeDestinos {

    private final AlmacenDeDestinos almacen;
    private final ConfiguracionActual configuracion;
    private final GuardadoAsincronoDeArchivo guardadoDeWarps;
    private final GuardadoAsincronoDeArchivo guardadoDeSpawns;
    private volatile CatalogoDeDestinos catalogo = CatalogoDeDestinos.VACIO;

    public RepositorioDeDestinos(AlmacenDeDestinos almacen, ConfiguracionActual configuracion,
                                 Path archivoDeWarps, Path archivoDeSpawns,
                                 ExecutorService ejecutorDeGuardado, Logger registro) {
        this.almacen = almacen;
        this.configuracion = configuracion;
        this.guardadoDeWarps = new GuardadoAsincronoDeArchivo(
                archivoDeWarps, () -> almacen.serializarWarps(catalogo), ejecutorDeGuardado, registro);
        this.guardadoDeSpawns = new GuardadoAsincronoDeArchivo(
                archivoDeSpawns, () -> almacen.serializarSpawns(catalogo), ejecutorDeGuardado, registro);
    }

    public CatalogoDeDestinos catalogo() {
        return catalogo;
    }

    public synchronized void recargarDesdeArchivos() {
        esperarGuardadosPendientes();
        catalogo = almacen.leer(configuracion.obtener());
    }

    public void esperarGuardadosPendientes() {
        guardadoDeWarps.esperarPendientes();
        guardadoDeSpawns.esperarPendientes();
    }

    public synchronized void establecerSpawn(PosicionGuardada posicion) {
        ConfiguracionDelSpawn ajustesDelSpawn = configuracion.obtener().spawn();
        catalogo = catalogo.conSpawn(new Spawn(ajustesDelSpawn.nombreVisibleDelSpawn(), posicion, ajustesDelSpawn.ajustes()));
        guardadoDeSpawns.solicitar();
    }

    public synchronized void establecerPrimerSpawn(PosicionGuardada posicion) {
        ConfiguracionDelSpawn ajustesDelSpawn = configuracion.obtener().spawn();
        catalogo = catalogo.conPrimerSpawn(new Spawn(ajustesDelSpawn.nombreVisibleDelPrimerSpawn(), posicion, ajustesDelSpawn.ajustes()));
        guardadoDeSpawns.solicitar();
    }

    public synchronized void establecerWarp(String nombre, PosicionGuardada posicion) {
        Optional<Warp> existente = catalogo.buscarWarp(nombre);
        String nombreDefinitivo = existente.map(Warp::nombre).orElse(nombre);
        Map<String, Object> ajustesPropios = existente.map(Warp::ajustesPropios).orElseGet(this::ajustesPropiosPorDefecto);
        Warp warp = almacen.construirWarp(nombreDefinitivo, posicion, ajustesPropios, configuracion.obtener().ajustesBaseDeWarps());
        catalogo = catalogo.conWarp(warp);
        guardadoDeWarps.solicitar();
    }

    public synchronized boolean eliminarWarp(String nombre) {
        if (catalogo.buscarWarp(nombre).isEmpty()) {
            return false;
        }
        catalogo = catalogo.sinWarp(nombre);
        guardadoDeWarps.solicitar();
        return true;
    }

    private Map<String, Object> ajustesPropiosPorDefecto() {
        return configuracion.obtener().ajustesBaseDeWarps().animacion()
                .<Map<String, Object>>map(animacion -> Map.of("animation", animacion.archivoGif(), "animation-duration", "auto"))
                .orElse(Map.of());
    }
}
