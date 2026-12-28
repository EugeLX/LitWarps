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

import com.litzux.litwarps.modelo.Destino;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class ServicioDeTeletransporte {

    private final ContextoDeTeletransporte contexto;
    private final Map<UUID, SesionDeTeletransporte> sesiones = new HashMap<>();
    private BukkitTask tarea;

    public ServicioDeTeletransporte(ContextoDeTeletransporte contexto) {
        this.contexto = contexto;
    }

    public void solicitar(Player jugador, Destino destino) {
        SesionDeTeletransporte existente = sesiones.get(jugador.getUniqueId());
        if (existente != null && !existente.terminada()) {
            contexto.mensajes().enviar(jugador, "teleport-in-progress");
            return;
        }
        Optional<Location> ubicacion = destino.posicion().aUbicacion();
        if (ubicacion.isEmpty()) {
            contexto.mensajes().enviar(jugador, "world-not-loaded", Map.of("%world%", destino.posicion().mundo()));
            return;
        }
        SesionDeTeletransporte sesion = new SesionDeTeletransporte(contexto, jugador, destino, ubicacion.get());
        sesiones.put(jugador.getUniqueId(), sesion);
        sesion.iniciar();
        asegurarTarea();
    }

    public void alRecibirDanio(Player jugador) {
        Optional.ofNullable(sesiones.get(jugador.getUniqueId())).ifPresent(SesionDeTeletransporte::alRecibirDanio);
    }

    public void alSalir(Player jugador) {
        SesionDeTeletransporte sesion = sesiones.remove(jugador.getUniqueId());
        if (sesion != null) {
            sesion.cancelar(null);
        }
        contexto.proteccion().liberar(jugador);
    }

    public boolean estaMostrandoPantalla(Player jugador) {
        SesionDeTeletransporte sesion = sesiones.get(jugador.getUniqueId());
        return sesion != null && sesion.estaMostrandoPantalla();
    }

    public void reafirmarMascaras() {
        contexto.mascaraDeReloj().reafirmar();
    }

    public boolean intentarSalirDelBloqueo(Player jugador) {
        SesionDeTeletransporte sesion = sesiones.get(jugador.getUniqueId());
        if (sesion == null || !sesion.estaBloqueado()) {
            return false;
        }
        sesion.refijarCamara();
        return true;
    }

    public void reocultarInventario(Player jugador) {
        contexto.plugin().getServer().getScheduler().runTask(contexto.plugin(), () -> {
            if (jugador.isOnline() && estaMostrandoPantalla(jugador)) {
                contexto.ocultador().ocultar(jugador);
            }
        });
    }

    public void cancelarTodas() {
        new ArrayList<>(sesiones.values()).forEach(sesion -> sesion.cancelar(null));
        sesiones.clear();
        contexto.proteccion().liberarTodas();
        detenerTarea();
    }

    private void asegurarTarea() {
        if (tarea == null) {
            tarea = contexto.plugin().getServer().getScheduler().runTaskTimer(contexto.plugin(), this::avanzarSesiones, 1L, 1L);
        }
    }

    private void avanzarSesiones() {
        Iterator<SesionDeTeletransporte> iterador = sesiones.values().iterator();
        while (iterador.hasNext()) {
            SesionDeTeletransporte sesion = iterador.next();
            sesion.avanzar();
            if (sesion.terminada()) {
                iterador.remove();
            }
        }
        if (sesiones.isEmpty()) {
            detenerTarea();
        }
    }

    private void detenerTarea() {
        if (tarea != null) {
            tarea.cancel();
            tarea = null;
        }
    }
}
