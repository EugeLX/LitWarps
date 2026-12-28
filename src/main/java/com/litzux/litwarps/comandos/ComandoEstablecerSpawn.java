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
import com.litzux.litwarps.persistencia.RepositorioDeDestinos;
import org.bukkit.entity.Player;

final class ComandoEstablecerSpawn extends ComandoDeJugador {

    private final RepositorioDeDestinos repositorio;
    private final boolean esPrimerSpawn;

    ComandoEstablecerSpawn(Mensajes mensajes, RepositorioDeDestinos repositorio, boolean esPrimerSpawn) {
        super(mensajes, true);
        this.repositorio = repositorio;
        this.esPrimerSpawn = esPrimerSpawn;
    }

    @Override
    protected void ejecutar(Player jugador, String[] argumentos) {
        PosicionGuardada posicion = PosicionGuardada.desde(jugador.getLocation());
        if (esPrimerSpawn) {
            repositorio.establecerPrimerSpawn(posicion);
            mensajes.enviar(jugador, "first-spawn-set");
        } else {
            repositorio.establecerSpawn(posicion);
            mensajes.enviar(jugador, "spawn-set");
        }
    }
}
