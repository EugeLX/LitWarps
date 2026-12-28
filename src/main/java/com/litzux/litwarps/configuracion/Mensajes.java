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

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.HashMap;
import java.util.Map;

public final class Mensajes {

    private static final MiniMessage FORMATO = MiniMessage.miniMessage();

    private volatile Map<String, String> textosPorClave = Map.of();

    public void recargar(YamlConfiguration archivo, YamlConfiguration predeterminados) {
        Map<String, String> nuevos = new HashMap<>();
        for (String clave : predeterminados.getKeys(false)) {
            nuevos.put(clave, archivo.getString(clave, predeterminados.getString(clave, clave)));
        }
        textosPorClave = Map.copyOf(nuevos);
    }

    public void enviar(Audience destinatario, String clave, Map<String, String> valores) {
        destinatario.sendMessage(componer(clave, valores));
    }

    public void enviar(Audience destinatario, String clave) {
        enviar(destinatario, clave, Map.of());
    }

    public Component componer(String clave, Map<String, String> valores) {
        return interpretar(textosPorClave.getOrDefault(clave, clave), valores);
    }

    public Component interpretar(String plantilla, Map<String, String> valores) {
        String prefijo = textosPorClave.getOrDefault("prefix", "");
        String texto = plantilla.replace("%prefix%", prefijo);
        for (Map.Entry<String, String> valor : valores.entrySet()) {
            texto = texto.replace(valor.getKey(), valor.getValue());
        }
        return FORMATO.deserialize(texto);
    }
}
