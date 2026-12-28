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

import com.litzux.litwarps.animacion.Animacion;
import com.litzux.litwarps.animacion.CapaDeTextoDelMundo;
import com.litzux.litwarps.configuracion.ConfiguracionDeAnimaciones;
import com.litzux.litwarps.animacion.PantallaDeAnimacion;
import com.litzux.litwarps.animacion.PantallaDeCofre;
import com.litzux.litwarps.animacion.PantallaDeDialogo;

final class FaseDeAnimacion extends FaseDeTeletransporte {

    private static final int ESPERA_EXTRA_MAXIMA_EN_TICKS = 100;

    private final Animacion animacion;
    private final int ticksTotales;
    private final boolean cambiaDeMundo;
    private final int tickDeTeletransporte;
    private final ConfiguracionDeAnimaciones configuracion;
    private int tick;
    private int ultimoFotograma = -1;
    private final PantallaDeAnimacion pantalla;
    private CapaDeTextoDelMundo textoDelMundo;
    private boolean mascaraActiva;
    private boolean teletransporteSolicitado;
    private boolean teletransporteCompletado;

    FaseDeAnimacion(Animacion animacion, int ticksTotales, boolean cambiaDeMundo, ConfiguracionDeAnimaciones configuracion) {
        this.animacion = animacion;
        this.ticksTotales = ticksTotales;
        this.cambiaDeMundo = cambiaDeMundo;
        this.configuracion = configuracion;
        this.pantalla = configuracion.usarDialogo() ? new PantallaDeDialogo() : new PantallaDeCofre();
        int tickCalculado = ticksTotales * configuracion.porcentajeDeTeletransporte() / 100;
        this.tickDeTeletransporte = Math.clamp(tickCalculado, 0, ticksTotales - 1);
    }

    @Override
    void avanzar(SesionDeTeletransporte sesion) {
        if (tick == 0) {
            sesion.activarProteccion();
            if (configuracion.bloquearJugador()) {
                sesion.bloquearJugador();
            }
            mascaraActiva = configuracion.ocultarEtiquetaDeInventario();
            if (mascaraActiva) {
                sesion.contexto().mascaraDeReloj().activar(sesion.jugador());
            }
            sesion.precargarDestino();
            sesion.iniciarSecuencia();
        }
        mantenerPantalla(sesion);
        if (cambiaDeMundo) {
            avanzarCambiandoDeMundo(sesion);
        } else {
            avanzarEnElMismoMundo(sesion);
        }
        tick++;
    }

    @Override
    void alAbandonar(SesionDeTeletransporte sesion) {
        var jugador = sesion.jugador();
        pantalla.cerrar(jugador);
        retirarTextoDelMundo();
        if (mascaraActiva) {
            mascaraActiva = false;
            sesion.contexto().mascaraDeReloj().liberar(jugador);
        }
        if (configuracion.usarMenuDePantalla() && pantalla.requiereOcultarInventario() && jugador.isOnline()) {
            jugador.updateInventory();
        }
    }

    @Override
    boolean estaMostrandoPantalla() {
        return true;
    }

    private void retirarTextoDelMundo() {
        if (textoDelMundo != null) {
            textoDelMundo.retirar();
            textoDelMundo = null;
        }
    }

    private void avanzarCambiandoDeMundo(SesionDeTeletransporte sesion) {
        if (!teletransporteSolicitado && tick >= ticksTotales - 1) {
            teletransporteSolicitado = true;
            retirarTextoDelMundo();
            sesion.teletransportar(exito -> {
                if (exito) {
                    teletransporteCompletado = true;
                } else {
                    sesion.cancelar("teleport-failed");
                }
            });
        }
        if (teletransporteCompletado) {
            sesion.pasarA(new FaseDeTeletransporteEnCurso(true));
        } else if (tick > ticksTotales + ESPERA_EXTRA_MAXIMA_EN_TICKS) {
            sesion.cancelar("teleport-failed");
        }
    }

    private void avanzarEnElMismoMundo(SesionDeTeletransporte sesion) {
        if (!teletransporteSolicitado && tick >= tickDeTeletransporte) {
            teletransporteSolicitado = true;
            sesion.teletransportar(exito -> {
                if (exito) {
                    teletransporteCompletado = true;
                } else {
                    sesion.cancelar("teleport-failed");
                }
            });
        }
        boolean animacionTerminada = tick >= ticksTotales - 1;
        if (animacionTerminada && teletransporteCompletado) {
            sesion.finalizar();
        } else if (tick > ticksTotales + ESPERA_EXTRA_MAXIMA_EN_TICKS) {
            sesion.cancelar("teleport-failed");
        }
    }

    private void mantenerPantalla(SesionDeTeletransporte sesion) {
        var contexto = sesion.contexto();
        var jugador = sesion.jugador();
        int fotograma = animacion.fotogramaEnTick(Math.min(tick, ticksTotales - 1));
        boolean cambioDeFotograma = fotograma != ultimoFotograma;
        boolean pantallaCerrada = configuracion.usarMenuDePantalla() && !pantalla.estaAbierta(jugador);
        boolean esperandoCambioDeMundo = cambiaDeMundo && teletransporteSolicitado;
        if (configuracion.usarTextoDelMundo() && !esperandoCambioDeMundo) {
            if (textoDelMundo == null) {
                textoDelMundo = new CapaDeTextoDelMundo(contexto.plugin(), jugador, configuracion.cubrirPantalla());
            }
            textoDelMundo.mostrar(animacion, fotograma);
        }
        if (configuracion.usarMenuDePantalla() && (cambioDeFotograma || pantallaCerrada)) {
            pantalla.mostrar(jugador, animacion, fotograma, configuracion.cubrirPantalla());
            if (pantalla.requiereOcultarInventario()) {
                contexto.ocultador().ocultar(jugador);
            }
        }
        ultimoFotograma = fotograma;
    }
}
