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

import java.util.Optional;

public record AjustesDeTeletransporte(
        boolean cancelarAlMoverse,
        int demoraEnSegundos,
        Optional<String> tituloDeDemora,
        Optional<String> subtituloDeDemora,
        Optional<String> tituloFinal,
        Optional<String> subtituloFinal,
        Optional<AjustesDeSonido> sonido,
        Optional<AjustesDeAnimacion> animacion) {

    public static final AjustesDeTeletransporte SIN_AJUSTES = new AjustesDeTeletransporte(
            true, 0,
            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
            Optional.empty(), Optional.empty());
}
