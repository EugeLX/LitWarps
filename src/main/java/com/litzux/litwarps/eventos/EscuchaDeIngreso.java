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
import com.litzux.litwarps.modelo.Spawn;
import com.litzux.litwarps.persistencia.CatalogoDeDestinos;
import com.litzux.litwarps.persistencia.RepositorioDeDestinos;
import com.litzux.litwarps.teletransporte.ProteccionTemporal;
import com.litzux.litwarps.teletransporte.ServicioDeTeletransporte;
import io.papermc.paper.event.player.AsyncPlayerSpawnLocationEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

import java.util.Optional;

public final class EscuchaDeIngreso implements Listener {

    private final Plugin plugin;
    private final ConfiguracionActual configuracion;
    private final RepositorioDeDestinos repositorio;
    private final ServicioDeTeletransporte servicio;
    private final ProteccionTemporal proteccion;

    public EscuchaDeIngreso(Plugin plugin, ConfiguracionActual configuracion, RepositorioDeDestinos repositorio,
                            ServicioDeTeletransporte servicio, ProteccionTemporal proteccion) {
        this.plugin = plugin;
        this.configuracion = configuracion;
        this.repositorio = repositorio;
        this.servicio = servicio;
        this.proteccion = proteccion;
    }

    @EventHandler
    public void alDefinirUbicacionDeIngreso(AsyncPlayerSpawnLocationEvent evento) {
        elegirDestino(evento.isNewPlayer(), configuracion.obtener().spawn(), repositorio.catalogo())
                .flatMap(spawn -> spawn.posicion().aUbicacion())
                .ifPresent(evento::setSpawnLocation);
    }

    @EventHandler
    public void alIngresar(PlayerJoinEvent evento) {
        proteccion.liberar(evento.getPlayer());
    }

    @EventHandler
    public void alSalir(PlayerQuitEvent evento) {
        servicio.alSalir(evento.getPlayer());
    }

    private Optional<Spawn> elegirDestino(boolean esNuevo, ConfiguracionDelSpawn ajustes, CatalogoDeDestinos catalogo) {
        if (esNuevo && ajustes.teletransportarEnPrimerIngreso()) {
            return catalogo.primerSpawnOSpawn();
        }
        return ajustes.teletransportarAlIngresar() ? catalogo.spawn() : Optional.empty();
    }
}
