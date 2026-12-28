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
package com.litzux.litwarps.comandos;

import com.litzux.litwarps.configuracion.Mensajes;
import com.litzux.litwarps.modelo.PosicionGuardada;
import com.litzux.litwarps.modelo.Warp;
import com.litzux.litwarps.persistencia.RepositorioDeDestinos;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

final class ComandoEstablecerWarp extends ComandoDeJugador {

    private final RepositorioDeDestinos repositorio;
    private final boolean eliminar;

    ComandoEstablecerWarp(Mensajes mensajes, RepositorioDeDestinos repositorio, boolean eliminar) {
        super(mensajes, true);
        this.repositorio = repositorio;
        this.eliminar = eliminar;
    }

    @Override
    protected void ejecutar(Player jugador, String[] argumentos) {
        if (argumentos.length != 1) {
            mensajes.enviar(jugador, eliminar ? "usage-delwarp" : "usage-setwarp");
        } else if (eliminar) {
            eliminarWarp(jugador, argumentos[0]);
        } else {
            establecerWarp(jugador, argumentos[0]);
        }
    }

    @Override
    protected List<String> sugerir(String[] argumentos) {
        if (!eliminar || argumentos.length != 1) {
            return List.of();
        }
        return repositorio.catalogo().nombresOrdenados().stream()
                .filter(nombre -> nombre.regionMatches(true, 0, argumentos[0], 0, argumentos[0].length()))
                .limit(50).toList();
    }

    private void establecerWarp(Player jugador, String nombre) {
        if (!Warp.esNombreValido(nombre)) {
            mensajes.enviar(jugador, "invalid-warp-name");
            return;
        }
        repositorio.establecerWarp(nombre, PosicionGuardada.desde(jugador.getLocation()));
        mensajes.enviar(jugador, "warp-set", Map.of("%warp-name%", nombre));
    }

    private void eliminarWarp(Player jugador, String nombre) {
        String clave = eliminarConResultado(nombre) ? "warp-deleted" : "warp-not-found";
        mensajes.enviar(jugador, clave, Map.of("%warp-name%", nombre));
    }

    private boolean eliminarConResultado(String nombre) {
        return repositorio.eliminarWarp(nombre);
    }
}
