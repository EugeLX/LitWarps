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

import java.util.OptionalLong;
import java.util.regex.Pattern;

public record AjustesDeAnimacion(String archivoGif, OptionalLong duracionPersonalizadaEnMs) {

    private static final Pattern NOMBRE_VALIDO = Pattern.compile("[A-Za-z0-9_.-]{1,100}\\.[gG][iI][fF]");

    public static boolean esNombreValido(String nombre) {
        return NOMBRE_VALIDO.matcher(nombre).matches();
    }
}
