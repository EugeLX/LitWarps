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

import com.litzux.litwarps.paquetes.PaquetesDeCamara;
import org.bukkit.entity.Player;

final class AnclajePorPaquetes {

    private final Player jugador;
    private final PaquetesDeCamara paquetes;
    private int identificador = -1;

    AnclajePorPaquetes(Player jugador, PaquetesDeCamara paquetes) {
        this.jugador = jugador;
        this.paquetes = paquetes;
    }

    boolean colocar() {
        if (!paquetes.anclajeFalsoDisponible()) {
            return false;
        }
        identificador = paquetes.nuevoIdentificadorDeEntidad(jugador.getWorld());
        return paquetes.mostrarAnclajeFalso(jugador, identificador, jugador.getEyeLocation())
                && paquetes.fijarCamaraEnAnclajeFalso(jugador, identificador);
    }

    void refijar() {
        if (identificador >= 0) {
            paquetes.fijarCamaraEnAnclajeFalso(jugador, identificador);
        }
    }

    void retirar() {
        if (identificador < 0) {
            return;
        }
        paquetes.restaurarCamara(jugador);
        paquetes.retirarAnclajeFalso(jugador, identificador);
        identificador = -1;
    }
}
