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
package com.litzux.litwarps.animacion;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

public final class GlifoDeFotograma {

    private static final int MARCADOR_ROJO = 0x01;
    private static final int MARCADOR_VERDE = 0x0B;
    private static final String CARACTER_DE_DESPLAZAMIENTO = "\uE000";
    private static final String CARACTER_DE_RETROCESO = "\uF8FF";
    private static final int PRIMER_CARACTER_DE_FOTOGRAMA = 0xE001;

    private GlifoDeFotograma() {
    }

    public static Component componer(Animacion animacion, int fotograma, boolean cubrir) {
        return construir(animacion, fotograma, cubrir, "");
    }

    public static Component componerParaBoton(Animacion animacion, int fotograma, boolean cubrir) {
        return construir(animacion, fotograma, cubrir, CARACTER_DE_RETROCESO);
    }

    private static Component construir(Animacion animacion, int fotograma, boolean cubrir, String sufijo) {
        int codigoDeAspecto = cubrir ? animacion.codigoDeAspecto() : 0;
        TextColor color = TextColor.color(MARCADOR_ROJO, MARCADOR_VERDE, codigoDeAspecto);
        String texto = CARACTER_DE_DESPLAZAMIENTO + (char) (PRIMER_CARACTER_DE_FOTOGRAMA + fotograma) + sufijo;
        return Component.text(texto).font(Key.key("litwarps", animacion.idDeRecurso())).color(color);
    }
}
