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
import com.litzux.litwarps.persistencia.RepositorioDeDestinos;
import com.litzux.litwarps.teletransporte.ServicioDeTeletransporte;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

final class ComandoWarp extends ComandoDeJugador {

    private final RepositorioDeDestinos repositorio;
    private final ServicioDeTeletransporte servicio;

    ComandoWarp(Mensajes mensajes, RepositorioDeDestinos repositorio, ServicioDeTeletransporte servicio) {
        super(mensajes, false);
        this.repositorio = repositorio;
        this.servicio = servicio;
    }

    @Override
    protected void ejecutar(Player jugador, String[] argumentos) {
        if (argumentos.length == 0) {
            listarWarps(jugador);
            return;
        }
        repositorio.catalogo().buscarWarp(argumentos[0]).ifPresentOrElse(
                warp -> servicio.solicitar(jugador, warp),
                () -> mensajes.enviar(jugador, "warp-not-found", Map.of("%warp-name%", argumentos[0])));
    }

    @Override
    protected List<String> sugerir(String[] argumentos) {
        if (argumentos.length != 1) {
            return List.of();
        }
        return repositorio.catalogo().nombresOrdenados().stream()
                .filter(nombre -> nombre.regionMatches(true, 0, argumentos[0], 0, argumentos[0].length()))
                .limit(50).toList();
    }

    private void listarWarps(Player jugador) {
        List<String> nombres = repositorio.catalogo().nombresOrdenados();
        if (nombres.isEmpty()) {
            mensajes.enviar(jugador, "warp-list-empty");
            return;
        }
        List<Component> entradas = nombres.stream()
                .map(nombre -> mensajes.componer("warp-list-entry", Map.of("%warp-name%", nombre)))
                .toList();
        mensajes.enviar(jugador, "warp-list-header", Map.of("%count%", String.valueOf(nombres.size())));
        jugador.sendMessage(Component.join(JoinConfiguration.separator(mensajes.componer("warp-list-separator", Map.of())), entradas));
    }
}
