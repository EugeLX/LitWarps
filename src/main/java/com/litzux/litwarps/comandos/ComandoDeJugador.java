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
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.List;

abstract class ComandoDeJugador implements TabExecutor {

    static final String PERMISO_DE_ADMINISTRACION = "litwarps.admin";

    protected final Mensajes mensajes;
    private final boolean requiereAdministracion;

    ComandoDeJugador(Mensajes mensajes, boolean requiereAdministracion) {
        this.mensajes = mensajes;
        this.requiereAdministracion = requiereAdministracion;
    }

    @Override
    public final boolean onCommand(CommandSender emisor, Command comando, String etiqueta, String[] argumentos) {
        if (!(emisor instanceof Player jugador)) {
            mensajes.enviar(emisor, "player-only");
        } else if (!tienePermiso(jugador)) {
            mensajes.enviar(jugador, "no-permission");
        } else {
            ejecutar(jugador, argumentos);
        }
        return true;
    }

    @Override
    public final List<String> onTabComplete(CommandSender emisor, Command comando, String etiqueta, String[] argumentos) {
        if (emisor instanceof Player jugador && tienePermiso(jugador)) {
            return sugerir(argumentos);
        }
        return List.of();
    }

    protected abstract void ejecutar(Player jugador, String[] argumentos);

    protected List<String> sugerir(String[] argumentos) {
        return List.of();
    }

    private boolean tienePermiso(Player jugador) {
        return !requiereAdministracion || jugador.hasPermission(PERMISO_DE_ADMINISTRACION);
    }
}
