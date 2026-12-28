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
import com.litzux.litwarps.persistencia.RepositorioDeDestinos;
import com.litzux.litwarps.recarga.RecargadorDeConfiguracion;
import com.litzux.litwarps.teletransporte.ServicioDeTeletransporte;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public final class RegistroDeComandos {

    private final JavaPlugin plugin;
    private final Map<String, TabExecutor> comandos;

    public RegistroDeComandos(JavaPlugin plugin, Mensajes mensajes, RepositorioDeDestinos repositorio,
                              ServicioDeTeletransporte servicio, RecargadorDeConfiguracion recargador,
                              GestorDeAnimaciones animaciones) {
        this.plugin = plugin;
        this.comandos = Map.of(
                "setspawn", new ComandoEstablecerSpawn(mensajes, repositorio, false),
                "setfirstspawn", new ComandoEstablecerSpawn(mensajes, repositorio, true),
                "setwarp", new ComandoEstablecerWarp(mensajes, repositorio, false),
                "delwarp", new ComandoEstablecerWarp(mensajes, repositorio, true),
                "warp", new ComandoWarp(mensajes, repositorio, servicio),
                "spawn", new ComandoIrAlSpawn(mensajes, repositorio, servicio, false),
                "firstspawn", new ComandoIrAlSpawn(mensajes, repositorio, servicio, true),
                "litwarps", new ComandoLitWarps(plugin, mensajes, recargador, animaciones));
    }

    public void registrar() {
        comandos.forEach((nombre, ejecutor) -> {
            var comando = plugin.getCommand(nombre);
            if (comando != null) {
                comando.setExecutor(ejecutor);
                comando.setTabCompleter(ejecutor);
            }
        });
    }
}
