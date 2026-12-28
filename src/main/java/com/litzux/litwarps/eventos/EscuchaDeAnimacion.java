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
package com.litzux.litwarps.eventos;

import com.litzux.litwarps.teletransporte.ServicioDeTeletransporte;
import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public final class EscuchaDeAnimacion implements Listener {

    private final ServicioDeTeletransporte servicio;

    public EscuchaDeAnimacion(ServicioDeTeletransporte servicio) {
        this.servicio = servicio;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void alRecibirDanio(EntityDamageEvent evento) {
        if (evento.getEntity() instanceof Player jugador && evento.getFinalDamage() > 0) {
            servicio.alRecibirDanio(jugador);
        }
    }

    @EventHandler
    public void alTerminarElTick(ServerTickEndEvent evento) {
        servicio.reafirmarMascaras();
    }

    @EventHandler
    public void alAgacharse(PlayerToggleSneakEvent evento) {
        if (evento.isSneaking() && servicio.intentarSalirDelBloqueo(evento.getPlayer())) {
            evento.setCancelled(true);
        }
    }

    @EventHandler
    public void alHacerClic(InventoryClickEvent evento) {
        if (evento.getWhoClicked() instanceof Player jugador && servicio.estaMostrandoPantalla(jugador)) {
            evento.setCancelled(true);
            servicio.reocultarInventario(jugador);
        }
    }

    @EventHandler
    public void alArrastrar(InventoryDragEvent evento) {
        if (evento.getWhoClicked() instanceof Player jugador && servicio.estaMostrandoPantalla(jugador)) {
            evento.setCancelled(true);
            servicio.reocultarInventario(jugador);
        }
    }
}
