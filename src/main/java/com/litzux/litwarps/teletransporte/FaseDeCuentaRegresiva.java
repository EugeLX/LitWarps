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

import org.bukkit.Location;

final class FaseDeCuentaRegresiva extends FaseDeTeletransporte {

    private static final int TICKS_POR_SEGUNDO = 20;
    private static final double DISTANCIA_MAXIMA_AL_CUADRADO = 0.0625;

    private int segundosRestantes;
    private int ticksTranscurridos;
    private Location origen;

    FaseDeCuentaRegresiva(int segundos) {
        this.segundosRestantes = segundos;
    }

    @Override
    void avanzar(SesionDeTeletransporte sesion) {
        if (origen == null) {
            origen = sesion.jugador().getLocation();
            sesion.contexto().avisos().mostrarCuentaRegresiva(sesion.jugador(), sesion.destino(), segundosRestantes);
        }
        if (sesion.destino().ajustes().cancelarAlMoverse() && seMovio(sesion)) {
            sesion.cancelar("teleport-cancelled-moved");
            return;
        }
        ticksTranscurridos++;
        if (ticksTranscurridos % TICKS_POR_SEGUNDO == 0) {
            avanzarUnSegundo(sesion);
        }
    }

    @Override
    void alRecibirDanio(SesionDeTeletransporte sesion) {
        if (sesion.destino().ajustes().cancelarAlMoverse()) {
            sesion.cancelar("teleport-cancelled-damaged");
        }
    }

    private void avanzarUnSegundo(SesionDeTeletransporte sesion) {
        segundosRestantes--;
        if (segundosRestantes <= 0) {
            sesion.pasarA(sesion.crearFaseDeEjecucion());
            return;
        }
        sesion.contexto().avisos().mostrarCuentaRegresiva(sesion.jugador(), sesion.destino(), segundosRestantes);
    }

    private boolean seMovio(SesionDeTeletransporte sesion) {
        Location actual = sesion.jugador().getLocation();
        double deltaX = actual.getX() - origen.getX();
        double deltaZ = actual.getZ() - origen.getZ();
        return deltaX * deltaX + deltaZ * deltaZ > DISTANCIA_MAXIMA_AL_CUADRADO;
    }
}
