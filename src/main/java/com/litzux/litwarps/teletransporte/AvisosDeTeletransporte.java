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

import com.litzux.litwarps.configuracion.Mensajes;
import com.litzux.litwarps.modelo.AjustesDeSonido;
import com.litzux.litwarps.modelo.Destino;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

public final class AvisosDeTeletransporte {

    private static final Title.Times TIEMPOS_DE_CUENTA = Title.Times.times(Duration.ZERO, Duration.ofMillis(1250), Duration.ofMillis(250));
    private static final Title.Times TIEMPOS_FINALES = Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(2), Duration.ofMillis(600));

    private final Mensajes mensajes;

    public AvisosDeTeletransporte(Mensajes mensajes) {
        this.mensajes = mensajes;
    }

    public void mostrarCuentaRegresiva(Player jugador, Destino destino, int segundos) {
        var ajustes = destino.ajustes();
        mostrar(jugador, destino, ajustes.tituloDeDemora(), ajustes.subtituloDeDemora(), segundos, TIEMPOS_DE_CUENTA);
    }

    public void mostrarFinal(Player jugador, Destino destino) {
        var ajustes = destino.ajustes();
        mostrar(jugador, destino, ajustes.tituloFinal(), ajustes.subtituloFinal(), 0, TIEMPOS_FINALES);
    }

    public void reproducirSonido(Player jugador, AjustesDeSonido sonido) {
        jugador.playSound(Sound.sound(sonido.clave(), Sound.Source.MASTER, sonido.volumen(), sonido.tono()), Sound.Emitter.self());
    }

    private void mostrar(Player jugador, Destino destino, Optional<String> titulo, Optional<String> subtitulo,
                         int segundos, Title.Times tiempos) {
        if (titulo.isEmpty() && subtitulo.isEmpty()) {
            return;
        }
        Map<String, String> valores = Map.of(destino.marcadorDeNombre(), destino.nombre(), "%seconds%", String.valueOf(segundos));
        Component principal = titulo.map(texto -> mensajes.interpretar(texto, valores)).orElse(Component.empty());
        Component secundario = subtitulo.map(texto -> mensajes.interpretar(texto, valores)).orElse(Component.empty());
        jugador.showTitle(Title.title(principal, secundario, tiempos));
    }
}
