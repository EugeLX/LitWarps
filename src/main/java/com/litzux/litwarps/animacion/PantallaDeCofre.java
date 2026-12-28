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
package com.litzux.litwarps.animacion;

import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.MenuType;

public final class PantallaDeCofre implements PantallaDeAnimacion {

    private InventoryView vista;

    @Override
    public void mostrar(Player jugador, Animacion animacion, int fotograma, boolean cubrir) {
        vista = MenuType.GENERIC_9X6.builder()
                .checkReachable(false)
                .title(GlifoDeFotograma.componer(animacion, fotograma, cubrir))
                .build(jugador);
        jugador.openInventory(vista);
    }

    @Override
    public boolean estaAbierta(Player jugador) {
        return vista != null && jugador.getOpenInventory().getTopInventory() == vista.getTopInventory();
    }

    @Override
    public void cerrar(Player jugador) {
        if (estaAbierta(jugador)) {
            jugador.closeInventory();
        }
        vista = null;
    }

    @Override
    public boolean requiereOcultarInventario() {
        return true;
    }
}
