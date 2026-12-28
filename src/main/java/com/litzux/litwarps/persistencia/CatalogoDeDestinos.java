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

import com.litzux.litwarps.modelo.AjustesDeTeletransporte;
import com.litzux.litwarps.modelo.Spawn;
import com.litzux.litwarps.modelo.Warp;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

public record CatalogoDeDestinos(
        Optional<Spawn> spawn,
        Optional<Spawn> primerSpawn,
        Map<String, Warp> warpsPorClave,
        List<String> nombresOrdenados) {

    public static final CatalogoDeDestinos VACIO =
            new CatalogoDeDestinos(Optional.empty(), Optional.empty(), Map.of(), List.of());

    public static CatalogoDeDestinos crear(Optional<Spawn> spawn, Optional<Spawn> primerSpawn, Collection<Warp> warps) {
        TreeMap<String, Warp> ordenados = new TreeMap<>();
        warps.forEach(warp -> ordenados.put(clave(warp.nombre()), warp));
        List<String> nombres = ordenados.values().stream().map(Warp::nombre).toList();
        return new CatalogoDeDestinos(spawn, primerSpawn, Map.copyOf(ordenados), nombres);
    }

    public static String clave(String nombreDeWarp) {
        return nombreDeWarp.toLowerCase(Locale.ROOT);
    }

    public Optional<Warp> buscarWarp(String nombre) {
        return Optional.ofNullable(warpsPorClave.get(clave(nombre)));
    }

    public Optional<Spawn> primerSpawnOSpawn() {
        return primerSpawn.isPresent() ? primerSpawn : spawn;
    }

    public CatalogoDeDestinos conSpawn(Spawn nuevo) {
        return crear(Optional.of(nuevo), primerSpawn, warpsPorClave.values());
    }

    public CatalogoDeDestinos conPrimerSpawn(Spawn nuevo) {
        return crear(spawn, Optional.of(nuevo), warpsPorClave.values());
    }

    public CatalogoDeDestinos conWarp(Warp nuevo) {
        TreeMap<String, Warp> copia = new TreeMap<>(warpsPorClave);
        copia.put(clave(nuevo.nombre()), nuevo);
        return crear(spawn, primerSpawn, copia.values());
    }

    public CatalogoDeDestinos sinWarp(String nombre) {
        TreeMap<String, Warp> copia = new TreeMap<>(warpsPorClave);
        copia.remove(clave(nombre));
        return crear(spawn, primerSpawn, copia.values());
    }

    public Set<String> archivosDeAnimacionUsados() {
        Set<String> nombres = new HashSet<>();
        spawn.ifPresent(destino -> agregarAnimacion(nombres, destino.ajustes()));
        primerSpawn.ifPresent(destino -> agregarAnimacion(nombres, destino.ajustes()));
        warpsPorClave.values().forEach(warp -> agregarAnimacion(nombres, warp.ajustes()));
        return nombres;
    }

    private void agregarAnimacion(Set<String> nombres, AjustesDeTeletransporte ajustes) {
        ajustes.animacion().ifPresent(animacion -> nombres.add(animacion.archivoGif()));
    }
}
