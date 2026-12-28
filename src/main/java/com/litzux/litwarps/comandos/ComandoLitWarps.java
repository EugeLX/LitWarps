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

import com.litzux.litwarps.animacion.GestorDeAnimaciones;
import com.litzux.litwarps.configuracion.Mensajes;
import com.litzux.litwarps.modelo.AjustesDeAnimacion;
import com.litzux.litwarps.recarga.RecargadorDeConfiguracion;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Locale;
import java.util.Map;

final class ComandoLitWarps implements TabExecutor {

    private static final String SUBCOMANDO_RECARGAR = "reload";
    private static final String SUBCOMANDO_DURACION = "animation-duration";

    private final Plugin plugin;
    private final Mensajes mensajes;
    private final RecargadorDeConfiguracion recargador;
    private final GestorDeAnimaciones animaciones;

    ComandoLitWarps(Plugin plugin, Mensajes mensajes, RecargadorDeConfiguracion recargador, GestorDeAnimaciones animaciones) {
        this.plugin = plugin;
        this.mensajes = mensajes;
        this.recargador = recargador;
        this.animaciones = animaciones;
    }

    @Override
    public boolean onCommand(CommandSender emisor, Command comando, String etiqueta, String[] argumentos) {
        if (!emisor.hasPermission(ComandoDeJugador.PERMISO_DE_ADMINISTRACION)) {
            mensajes.enviar(emisor, "no-permission");
        } else if (argumentos.length == 1 && argumentos[0].equalsIgnoreCase(SUBCOMANDO_RECARGAR)) {
            recargador.recargar(emisor);
        } else if (argumentos.length == 2 && argumentos[0].equalsIgnoreCase(SUBCOMANDO_DURACION)) {
            medirDuracion(emisor, argumentos[1]);
        } else {
            mensajes.enviar(emisor, "usage-litwarps");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender emisor, Command comando, String etiqueta, String[] argumentos) {
        if (!emisor.hasPermission(ComandoDeJugador.PERMISO_DE_ADMINISTRACION)) {
            return List.of();
        }
        if (argumentos.length == 1) {
            return filtrar(List.of(SUBCOMANDO_RECARGAR, SUBCOMANDO_DURACION), argumentos[0]);
        }
        if (argumentos.length == 2 && argumentos[0].equalsIgnoreCase(SUBCOMANDO_DURACION)) {
            return filtrar(animaciones.fuente().nombresDisponibles(), argumentos[1]);
        }
        return List.of();
    }

    private void medirDuracion(CommandSender emisor, String entrada) {
        String archivo = entrada.toLowerCase(Locale.ROOT).endsWith(".gif") ? entrada : entrada + ".gif";
        if (!AjustesDeAnimacion.esNombreValido(archivo)) {
            mensajes.enviar(emisor, "animation-not-found", Map.of("%gif%", entrada));
            return;
        }
        animaciones.medir(archivo).thenAccept(medicion -> Bukkit.getScheduler().runTask(plugin, () -> {
            if (medicion.isEmpty()) {
                mensajes.enviar(emisor, "animation-not-found", Map.of("%gif%", archivo));
                return;
            }
            var datos = medicion.get();
            mensajes.enviar(emisor, "animation-duration-result", Map.of(
                    "%gif%", datos.archivo(),
                    "%duration%", String.valueOf(datos.duracionEnMs()),
                    "%frames%", String.valueOf(datos.fotogramas())));
        }));
    }

    private List<String> filtrar(List<String> opciones, String prefijo) {
        return opciones.stream().filter(opcion -> opcion.regionMatches(true, 0, prefijo, 0, prefijo.length())).toList();
    }
}
