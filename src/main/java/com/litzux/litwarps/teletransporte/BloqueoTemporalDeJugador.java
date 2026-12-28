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

public final class BloqueoTemporalDeJugador {

    private final Player jugador;
    private final PaquetesDeCamara paquetes;
    private AnclajePorPaquetes anclaje;
    private boolean activo;

    public BloqueoTemporalDeJugador(Player jugador, PaquetesDeCamara paquetes) {
        this.jugador = jugador;
        this.paquetes = paquetes;
    }

    public boolean activar() {
        if (activo) {
            return true;
        }
        if (!paquetes.estaDisponible() || !paquetes.anclajeFalsoDisponible()) {
            return false;
        }
        paquetes.mostrarComoEspectador(jugador);
        activo = true;
        anclar();
        if (anclaje == null) {
            liberar();
            return false;
        }
        return true;
    }

    public void anclar() {
        if (!activo || anclaje != null) {
            return;
        }
        AnclajePorPaquetes nuevo = new AnclajePorPaquetes(jugador, paquetes);
        if (nuevo.colocar()) {
            anclaje = nuevo;
        }
    }

    public boolean estaActivo() {
        return activo && anclaje != null;
    }

    public void refijarCamara() {
        if (estaActivo()) {
            anclaje.refijar();
        }
    }

    public void soltarAnclaje() {
        if (anclaje != null) {
            anclaje.retirar();
            anclaje = null;
        }
    }

    public void liberar() {
        if (!activo) {
            return;
        }
        activo = false;
        soltarAnclaje();
        paquetes.restaurarModo(jugador);
    }
}
