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

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.plugin.Plugin;

public final class CapaDeTextoDelMundo {

    private static final int LINEA_MAXIMA = 10_000;

    private final Plugin plugin;
    private final Player jugador;
    private final boolean cubrir;
    private TextDisplay pantalla;
    private int ultimoFotograma = -1;

    public CapaDeTextoDelMundo(Plugin plugin, Player jugador, boolean cubrir) {
        this.cubrir = cubrir;
        this.plugin = plugin;
        this.jugador = jugador;
    }

    public void mostrar(Animacion animacion, int fotograma) {
        if (pantalla == null || !pantalla.isValid()) {
            crear(animacion, fotograma);
            return;
        }
        if (fotograma != ultimoFotograma) {
            pantalla.text(GlifoDeFotograma.componer(animacion, fotograma, cubrir));
            ultimoFotograma = fotograma;
        }
    }

    public void retirar() {
        if (pantalla != null) {
            pantalla.remove();
            pantalla = null;
        }
        ultimoFotograma = -1;
    }

    private void crear(Animacion animacion, int fotograma) {
        Location ojos = jugador.getEyeLocation();
        pantalla = ojos.getWorld().spawn(ojos, TextDisplay.class, nueva -> {
            nueva.setPersistent(false);
            nueva.setVisibleByDefault(false);
            nueva.setInvulnerable(true);
            nueva.setGravity(false);
            nueva.setBillboard(Display.Billboard.CENTER);
            nueva.setDefaultBackground(false);
            nueva.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
            nueva.setShadowed(false);
            nueva.setSeeThrough(false);
            nueva.setBrightness(new Display.Brightness(15, 15));
            nueva.setLineWidth(LINEA_MAXIMA);
            nueva.text(GlifoDeFotograma.componer(animacion, fotograma, cubrir));
        });
        jugador.showEntity(plugin, pantalla);
        jugador.addPassenger(pantalla);
        ultimoFotograma = fotograma;
    }
}
