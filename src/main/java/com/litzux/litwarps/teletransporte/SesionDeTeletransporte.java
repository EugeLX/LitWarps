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
import com.litzux.litwarps.modelo.AjustesDeAnimacion;
import com.litzux.litwarps.modelo.Destino;
import io.papermc.paper.entity.TeleportFlag;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.function.Consumer;

final class SesionDeTeletransporte {

    private final ContextoDeTeletransporte contexto;
    private final Player jugador;
    private final Destino destino;
    private final Location ubicacionDestino;
    private BloqueoTemporalDeJugador bloqueo;
    private FaseDeTeletransporte fase;
    private boolean terminada;
    private boolean secuenciaIniciada;
    private boolean sonidoReproducido;
    private int ticksDeSecuencia;

    SesionDeTeletransporte(ContextoDeTeletransporte contexto, Player jugador, Destino destino, Location ubicacionDestino) {
        this.contexto = contexto;
        this.jugador = jugador;
        this.destino = destino;
        this.ubicacionDestino = ubicacionDestino;
    }

    ContextoDeTeletransporte contexto() {
        return contexto;
    }

    Player jugador() {
        return jugador;
    }

    Destino destino() {
        return destino;
    }

    boolean terminada() {
        return terminada;
    }

    boolean estaBloqueado() {
        return !terminada && bloqueo != null && bloqueo.estaActivo();
    }

    void refijarCamara() {
        if (bloqueo != null) {
            bloqueo.refijarCamara();
        }
    }

    boolean estaMostrandoPantalla() {
        return !terminada && fase != null && fase.estaMostrandoPantalla();
    }

    void iniciar() {
        int demora = destino.ajustes().demoraEnSegundos();
        pasarA(demora > 0 ? new FaseDeCuentaRegresiva(demora) : crearFaseDeEjecucion());
    }

    void avanzar() {
        if (terminada) {
            return;
        }
        if (!jugador.isOnline() || jugador.isDead()) {
            cancelar(null);
            return;
        }
        fase.avanzar(this);
        reproducirSonidoSiCorresponde();
    }

    void pasarA(FaseDeTeletransporte nueva) {
        if (fase != null) {
            fase.alAbandonar(this);
        }
        fase = nueva;
    }

    void alRecibirDanio() {
        if (!terminada) {
            fase.alRecibirDanio(this);
        }
    }

    FaseDeTeletransporte crearFaseDeEjecucion() {
        Optional<Animacion> animacion = destino.ajustes().animacion()
                .flatMap(ajustes -> contexto.animaciones().obtener(ajustes.archivoGif()));
        var configuracion = contexto.configuracion().obtener().animaciones();
        boolean hayPantalla = configuracion.usarMenuDePantalla() || configuracion.usarTextoDelMundo();
        if (animacion.isEmpty() || !hayPantalla) {
            return new FaseDeTeletransporteEnCurso(false);
        }
        long duracion = destino.ajustes().animacion()
                .map(AjustesDeAnimacion::duracionPersonalizadaEnMs)
                .orElse(OptionalLong.empty())
                .orElse(animacion.get().duracionNaturalEnMs());
        return new FaseDeAnimacion(animacion.get(), Animacion.ticksPara(duracion), cambiaDeMundo(), configuracion);
    }

    boolean cambiaDeMundo() {
        return !jugador.getWorld().getUID().equals(ubicacionDestino.getWorld().getUID());
    }

    void activarProteccion() {
        if (contexto.configuracion().obtener().animaciones().protegerDuranteTeletransporte()) {
            contexto.proteccion().activar(jugador);
        }
    }

    void precargarDestino() {
        ubicacionDestino.getWorld().getChunkAtAsync(ubicacionDestino);
    }

    void iniciarSecuencia() {
        secuenciaIniciada = true;
    }

    void bloquearJugador() {
        BloqueoTemporalDeJugador nuevo = new BloqueoTemporalDeJugador(jugador, contexto.paquetesDeCamara());
        if (nuevo.activar()) {
            bloqueo = nuevo;
        }
    }

    void teletransportar(Consumer<Boolean> alCompletar) {
        boolean cruzaDeMundo = cambiaDeMundo();
        if (bloqueo != null) {
            bloqueo.soltarAnclaje();
        }
        jugador.teleportAsync(ubicacionDestino, PlayerTeleportEvent.TeleportCause.COMMAND, banderasDeTeletransporte(cruzaDeMundo))
                .whenComplete((exito, error) -> enHiloPrincipal(() -> {
                    boolean completado = error == null && Boolean.TRUE.equals(exito);
                    if (completado && !cruzaDeMundo && !terminada && bloqueo != null) {
                        bloqueo.anclar();
                    }
                    alCompletar.accept(completado);
                }));
    }

    @SuppressWarnings("removal")
    private TeleportFlag[] banderasDeTeletransporte(boolean cruzaDeMundo) {
        return cruzaDeMundo
                ? new TeleportFlag[0]
                : new TeleportFlag[]{TeleportFlag.EntityState.RETAIN_PASSENGERS, TeleportFlag.EntityState.RETAIN_OPEN_INVENTORY};
    }

    private void protegerTrasElTeletransporte() {
        int ticks = contexto.configuracion().obtener().animaciones().ticksDeProteccionPosterior();
        if (ticks > 0) {
            contexto.proteccion().mantenerPorTicks(jugador, ticks);
        } else {
            contexto.proteccion().liberar(jugador);
        }
    }

    private void liberarBloqueo() {
        if (bloqueo != null) {
            bloqueo.liberar();
            bloqueo = null;
        }
    }

    void finalizar() {
        if (terminada) {
            return;
        }
        terminada = true;
        fase.alAbandonar(this);
        reproducirSonidoPendiente();
        liberarBloqueo();
        protegerTrasElTeletransporte();
        contexto.avisos().mostrarFinal(jugador, destino);
    }

    void cancelar(String claveDeMensaje) {
        if (terminada) {
            return;
        }
        terminada = true;
        if (fase != null) {
            fase.alAbandonar(this);
        }
        liberarBloqueo();
        contexto.proteccion().liberar(jugador);
        if (claveDeMensaje != null && jugador.isOnline()) {
            contexto.mensajes().enviar(jugador, claveDeMensaje, Map.of(destino.marcadorDeNombre(), destino.nombre()));
        }
    }

    private void reproducirSonidoSiCorresponde() {
        if (!secuenciaIniciada || sonidoReproducido || terminada) {
            return;
        }
        ticksDeSecuencia++;
        destino.ajustes().sonido().ifPresent(sonido -> {
            if (ticksDeSecuencia * Animacion.MILISEGUNDOS_POR_TICK >= sonido.retrasoEnMs()) {
                sonidoReproducido = true;
                contexto.avisos().reproducirSonido(jugador, sonido);
            }
        });
    }

    private void reproducirSonidoPendiente() {
        if (!sonidoReproducido) {
            sonidoReproducido = true;
            destino.ajustes().sonido().ifPresent(sonido -> contexto.avisos().reproducirSonido(jugador, sonido));
        }
    }

    private void enHiloPrincipal(Runnable accion) {
        if (Bukkit.isPrimaryThread()) {
            accion.run();
        } else {
            Bukkit.getScheduler().runTask(contexto.plugin(), accion);
        }
    }
}
