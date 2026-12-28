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
package com.litzux.litwarps.eventos;

import com.litzux.litwarps.configuracion.ConfiguracionActual;
import com.litzux.litwarps.configuracion.ConfiguracionDelSpawn;
import com.litzux.litwarps.persistencia.RepositorioDeDestinos;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class EscuchaDeReaparicion implements Listener {

    private final ConfiguracionActual configuracion;
    private final RepositorioDeDestinos repositorio;

    public EscuchaDeReaparicion(ConfiguracionActual configuracion, RepositorioDeDestinos repositorio) {
        this.configuracion = configuracion;
        this.repositorio = repositorio;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void alReaparecer(PlayerRespawnEvent evento) {
        if (evento.getRespawnReason() != PlayerRespawnEvent.RespawnReason.DEATH || !debeIrAlSpawn(evento)) {
            return;
        }
        repositorio.catalogo().spawn()
                .flatMap(spawn -> spawn.posicion().aUbicacion())
                .ifPresent(evento::setRespawnLocation);
    }

    private boolean debeIrAlSpawn(PlayerRespawnEvent evento) {
        ConfiguracionDelSpawn ajustes = configuracion.obtener().spawn();
        boolean tienePuntoDeReaparicion = evento.isBedSpawn() || evento.isAnchorSpawn();
        return ajustes.ignorarPuntoDeReaparicion() || (ajustes.teletransportarAlReaparecer() && !tienePuntoDeReaparicion);
    }
}
