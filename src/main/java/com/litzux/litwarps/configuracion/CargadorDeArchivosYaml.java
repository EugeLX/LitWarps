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
package com.litzux.litwarps.configuracion;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class CargadorDeArchivosYaml {

    private final JavaPlugin plugin;

    public CargadorDeArchivosYaml(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void copiarSiNoExiste(String nombreDeArchivo) {
        if (!new File(plugin.getDataFolder(), nombreDeArchivo).exists()) {
            plugin.saveResource(nombreDeArchivo, false);
        }
    }

    public YamlConfiguration cargar(String nombreDeArchivo) {
        File archivo = new File(plugin.getDataFolder(), nombreDeArchivo);
        if (!archivo.exists()) {
            plugin.saveResource(nombreDeArchivo, false);
        }
        return YamlConfiguration.loadConfiguration(archivo);
    }
}
