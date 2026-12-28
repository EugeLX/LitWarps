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
package com.litzux.litwarps;

import net.kyori.adventure.text.Component;
import org.bukkit.command.ConsoleCommandSender;

import java.util.List;

final class Banner {

    private static final List<String> LINEAS = List.of(
            "     __   _ __ _      __                ",
            "    / /  (_) /| | /| / /__ ________  ___",
            "   / /__/ / __/ |/ |/ / _ `/ __/ _ \\(_-<",
            "  /____/_/\\__/|__/|__/\\_,_/_/ / .__/___/",
            "                             /_/    ");

    private Banner() {
    }

    static void mostrar(ConsoleCommandSender consola) {
        LINEAS.forEach(linea -> consola.sendMessage(Component.text(linea)));
    }
}
