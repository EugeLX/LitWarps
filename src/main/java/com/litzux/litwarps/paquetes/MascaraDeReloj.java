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
package com.litzux.litwarps.paquetes;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MascaraDeReloj {

    private static final long TIEMPO_DE_JUEGO_DE_SENAL = -16_000L;

    private enum FormaDelPaquete { TRES_PARAMETROS, CON_RELOJES }

    private record HoraPrevia(boolean personalizada, long desfase, boolean relativa) {
    }

    private final AccesoAlServidor acceso;
    private final Logger registro;
    private final Map<UUID, HoraPrevia> horasPrevias = new HashMap<>();
    private Constructor<?> constructorDelPaquete;
    private FormaDelPaquete forma;
    private boolean disponible;

    public MascaraDeReloj(AccesoAlServidor acceso, Logger registro) {
        this.acceso = acceso;
        this.registro = registro;
        if (acceso != null) {
            prepararPaquete();
        }
    }

    public void activar(Player jugador) {
        if (!disponible) {
            return;
        }
        horasPrevias.computeIfAbsent(jugador.getUniqueId(), id -> new HoraPrevia(
                !(jugador.isPlayerTimeRelative() && jugador.getPlayerTimeOffset() == 0),
                jugador.getPlayerTimeOffset(), jugador.isPlayerTimeRelative()));
        enviarSenal(jugador);
    }

    public void reafirmar() {
        if (!disponible || horasPrevias.isEmpty()) {
            return;
        }
        horasPrevias.keySet().removeIf(id -> Bukkit.getPlayer(id) == null);
        for (UUID id : horasPrevias.keySet()) {
            Player jugador = Bukkit.getPlayer(id);
            if (jugador != null) {
                enviarSenal(jugador);
            }
        }
    }

    public void liberar(Player jugador) {
        HoraPrevia previa = horasPrevias.remove(jugador.getUniqueId());
        if (previa == null) {
            return;
        }
        if (previa.personalizada()) {
            jugador.setPlayerTime(previa.desfase(), previa.relativa());
        } else {
            jugador.resetPlayerTime();
        }
    }

    private void enviarSenal(Player jugador) {
        try {
            Object paquete = forma == FormaDelPaquete.TRES_PARAMETROS
                    ? constructorDelPaquete.newInstance(TIEMPO_DE_JUEGO_DE_SENAL, jugador.getWorld().getTime(), true)
                    : constructorDelPaquete.newInstance(TIEMPO_DE_JUEGO_DE_SENAL, Map.of());
            acceso.enviar(jugador, paquete);
        } catch (ReflectiveOperationException | RuntimeException error) {
            disponible = false;
            registro.log(Level.WARNING, "Fallo la mascara por reloj; se desactiva hasta reiniciar.", error);
        }
    }

    private void prepararPaquete() {
        try {
            Class<?> paquete = Class.forName("net.minecraft.network.protocol.game.ClientboundSetTimePacket");
            for (Constructor<?> candidato : paquete.getConstructors()) {
                Class<?>[] tipos = candidato.getParameterTypes();
                if (tipos.length == 3 && tipos[0] == long.class && tipos[1] == long.class && tipos[2] == boolean.class) {
                    registrar(candidato, FormaDelPaquete.TRES_PARAMETROS);
                } else if (tipos.length == 2 && tipos[0] == long.class && Map.class.isAssignableFrom(tipos[1])) {
                    registrar(candidato, FormaDelPaquete.CON_RELOJES);
                }
            }
            if (!disponible) {
                registro.warning("ClientboundSetTimePacket no tiene un constructor conocido. Constructores: "
                        + Arrays.toString(paquete.getConstructors()));
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            registro.log(Level.WARNING, "No se pudo preparar la mascara por reloj.", error);
        }
    }

    private void registrar(Constructor<?> candidato, FormaDelPaquete formaDelCandidato) {
        constructorDelPaquete = candidato;
        forma = formaDelCandidato;
        disponible = true;
    }
}
