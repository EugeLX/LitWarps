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
import com.litzux.litwarps.modelo.Spawn;
import com.litzux.litwarps.persistencia.RepositorioDeDestinos;
import com.litzux.litwarps.teletransporte.ServicioDeTeletransporte;
import org.bukkit.entity.Player;

import java.util.Optional;

final class ComandoIrAlSpawn extends ComandoDeJugador {

    private final RepositorioDeDestinos repositorio;
    private final ServicioDeTeletransporte servicio;
    private final boolean esPrimerSpawn;

    ComandoIrAlSpawn(Mensajes mensajes, RepositorioDeDestinos repositorio,
                     ServicioDeTeletransporte servicio, boolean esPrimerSpawn) {
        super(mensajes, esPrimerSpawn);
        this.repositorio = repositorio;
        this.servicio = servicio;
        this.esPrimerSpawn = esPrimerSpawn;
    }

    @Override
    protected void ejecutar(Player jugador, String[] argumentos) {
        var catalogo = repositorio.catalogo();
        Optional<Spawn> destino = esPrimerSpawn ? catalogo.primerSpawnOSpawn() : catalogo.spawn();
        destino.ifPresentOrElse(
                spawn -> servicio.solicitar(jugador, spawn),
                () -> mensajes.enviar(jugador, esPrimerSpawn ? "first-spawn-not-set" : "spawn-not-set"));
    }
}
