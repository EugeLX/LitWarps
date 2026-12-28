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
package com.litzux.litwarps.teletransporte;

import com.litzux.litwarps.animacion.GestorDeAnimaciones;
import com.litzux.litwarps.animacion.OcultadorDeInventario;
import com.litzux.litwarps.configuracion.ConfiguracionActual;
import com.litzux.litwarps.configuracion.Mensajes;
import com.litzux.litwarps.paquetes.MascaraDeReloj;
import com.litzux.litwarps.paquetes.PaquetesDeCamara;
import org.bukkit.plugin.Plugin;

public record ContextoDeTeletransporte(
        Plugin plugin,
        ConfiguracionActual configuracion,
        Mensajes mensajes,
        GestorDeAnimaciones animaciones,
        ProteccionTemporal proteccion,
        AvisosDeTeletransporte avisos,
        OcultadorDeInventario ocultador,
        PaquetesDeCamara paquetesDeCamara,
        MascaraDeReloj mascaraDeReloj) {
}
