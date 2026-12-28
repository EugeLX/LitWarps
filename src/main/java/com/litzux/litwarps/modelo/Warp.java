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

import java.util.Map;
import java.util.regex.Pattern;
import java.util.Set;

public record Warp(
        String nombre,
        PosicionGuardada posicion,
        Map<String, Object> ajustesPropios,
        AjustesDeTeletransporte ajustes) implements Destino {

    private static final Pattern NOMBRE_VALIDO = Pattern.compile("[A-Za-z][A-Za-z0-9_-]{0,31}");
    private static final Set<String> PALABRAS_RESERVADAS_DE_YAML =
            Set.of("y", "n", "yes", "no", "on", "off", "true", "false", "null", "config-ver");

    public static boolean esNombreValido(String nombre) {
        return NOMBRE_VALIDO.matcher(nombre).matches()
                && !PALABRAS_RESERVADAS_DE_YAML.contains(nombre.toLowerCase());
    }

    @Override
    public String marcadorDeNombre() {
        return "%warp-name%";
    }
}
