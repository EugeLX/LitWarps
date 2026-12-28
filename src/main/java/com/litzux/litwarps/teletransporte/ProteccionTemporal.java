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

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ProteccionTemporal {

    private final Plugin plugin;
    private final NamespacedKey marcador;
    private final Map<UUID, BukkitTask> temporizadores = new HashMap<>();

    public ProteccionTemporal(Plugin plugin) {
        this.plugin = plugin;
        this.marcador = new NamespacedKey(plugin, "proteccion-temporal");
    }

    public void activar(Player jugador) {
        PersistentDataContainer datos = jugador.getPersistentDataContainer();
        if (jugador.isInvulnerable() || datos.has(marcador)) {
            return;
        }
        jugador.setInvulnerable(true);
        datos.set(marcador, PersistentDataType.BYTE, (byte) 1);
    }

    public void mantenerPorTicks(Player jugador, int ticks) {
        activar(jugador);
        cancelarTemporizador(jugador.getUniqueId());
        UUID identificador = jugador.getUniqueId();
        temporizadores.put(identificador, plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            temporizadores.remove(identificador);
            liberar(jugador);
        }, ticks));
    }

    public void liberar(Player jugador) {
        cancelarTemporizador(jugador.getUniqueId());
        PersistentDataContainer datos = jugador.getPersistentDataContainer();
        if (datos.has(marcador)) {
            datos.remove(marcador);
            jugador.setInvulnerable(false);
        }
    }

    public void liberarTodas() {
        for (UUID identificador : new ArrayList<>(temporizadores.keySet())) {
            Player jugador = Bukkit.getPlayer(identificador);
            if (jugador != null) {
                liberar(jugador);
            }
        }
        temporizadores.clear();
    }

    private void cancelarTemporizador(UUID identificador) {
        BukkitTask pendiente = temporizadores.remove(identificador);
        if (pendiente != null) {
            pendiente.cancel();
        }
    }
}
