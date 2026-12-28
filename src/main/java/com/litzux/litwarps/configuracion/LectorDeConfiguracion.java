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

import com.litzux.litwarps.modelo.AjustesDeTeletransporte;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;

public final class LectorDeConfiguracion {

    private final LectorDeAjustes lectorDeAjustes;

    public LectorDeConfiguracion(LectorDeAjustes lectorDeAjustes) {
        this.lectorDeAjustes = lectorDeAjustes;
    }

    public ConfiguracionDelPlugin leer(ConfigurationSection raiz) {
        return new ConfiguracionDelPlugin(
                leerSpawn(seccion(raiz, "spawn")),
                lectorDeAjustes.leer(seccion(seccion(raiz, "warps"), "defaults"), AjustesDeTeletransporte.SIN_AJUSTES),
                leerAnimaciones(seccion(raiz, "animations")),
                leerTexturePack(seccion(raiz, "resource-pack")),
                raiz.getBoolean("debug", false));
    }

    private ConfiguracionDelSpawn leerSpawn(ConfigurationSection spawn) {
        return new ConfiguracionDelSpawn(
                spawn.getString("display-name", "Spawn"),
                spawn.getString("first-spawn-display-name", "First Spawn"),
                spawn.getBoolean("teleport-on-first-join", true),
                spawn.getBoolean("teleport-on-join", false),
                spawn.getBoolean("teleport-on-respawn", true),
                spawn.getBoolean("ignore-respawn-point", false),
                lectorDeAjustes.leer(seccion(spawn, "teleport"), AjustesDeTeletransporte.SIN_AJUSTES));
    }

    private ConfiguracionDeAnimaciones leerAnimaciones(ConfigurationSection animaciones) {
        return new ConfiguracionDeAnimaciones(
                animaciones.getBoolean("menu-screen", true),
                animaciones.getBoolean("world-text", false),
                Math.clamp(animaciones.getInt("teleport-at-percent", 50), 0, 100),
                animaciones.getBoolean("protect-during-teleport", true),
                animaciones.getBoolean("lock-player", true),
                !"stretch".equalsIgnoreCase(animaciones.getString("fullscreen-fit", "cover")),
                animaciones.getBoolean("hide-inventory-label", false),
                "dialog".equalsIgnoreCase(animaciones.getString("screen-type", "chest")),
                Math.max(0, animaciones.getInt("protect-after-teleport-ticks", 0)));
    }

    private ConfiguracionDelTexturePack leerTexturePack(ConfigurationSection paquete) {
        return new ConfiguracionDelTexturePack(
                paquete.getBoolean("generate", true),
                Math.clamp(paquete.getInt("menu-gui-width", 480), 160, 4096),
                paquete.getBoolean("pixel-art-scaling", true),
                paquete.getBoolean("fullscreen-shader", true),
                paquete.getBoolean("hide-slot-highlight", false));
    }

    private ConfigurationSection seccion(ConfigurationSection padre, String nombre) {
        ConfigurationSection seccion = padre.getConfigurationSection(nombre);
        return seccion != null ? seccion : new MemoryConfiguration();
    }
}
