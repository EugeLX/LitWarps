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
package com.litzux.litwarps.modelo;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Optional;

public record PosicionGuardada(String mundo, double x, double y, double z, float yaw, float pitch) {

    public static PosicionGuardada desde(Location ubicacion) {
        return new PosicionGuardada(
                ubicacion.getWorld().getName(),
                ubicacion.getX(), ubicacion.getY(), ubicacion.getZ(),
                ubicacion.getYaw(), ubicacion.getPitch());
    }

    public Optional<Location> aUbicacion() {
        World mundoCargado = Bukkit.getWorld(mundo);
        return Optional.ofNullable(mundoCargado)
                .map(m -> new Location(m, x, y, z, yaw, pitch));
    }
}
