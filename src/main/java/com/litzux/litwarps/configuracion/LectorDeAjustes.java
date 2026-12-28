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
package com.litzux.litwarps.configuracion;

import com.litzux.litwarps.modelo.AjustesDeAnimacion;
import com.litzux.litwarps.modelo.AjustesDeSonido;
import com.litzux.litwarps.modelo.AjustesDeTeletransporte;
import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Collection;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.logging.Logger;

public final class LectorDeAjustes {

    private final Logger registro;

    public LectorDeAjustes(Logger registro) {
        this.registro = registro;
    }

    public AjustesDeTeletransporte leer(ConfigurationSection seccion, AjustesDeTeletransporte base) {
        return new AjustesDeTeletransporte(
                seccion.getBoolean("cancel-on-move", base.cancelarAlMoverse()),
                Math.max(0, seccion.getInt("delay-seconds", base.demoraEnSegundos())),
                leerTextoOpcional(seccion, "title-delay", base.tituloDeDemora()),
                leerTextoOpcional(seccion, "subtitle-delay", base.subtituloDeDemora()),
                leerTextoOpcional(seccion, "title-finish", base.tituloFinal()),
                leerTextoOpcional(seccion, "subtitle-finish", base.subtituloFinal()),
                leerSonido(seccion, base.sonido()),
                leerAnimacion(seccion, base.animacion()));
    }

    private Optional<String> leerTextoOpcional(ConfigurationSection seccion, String ruta, Optional<String> porDefecto) {
        if (!seccion.contains(ruta)) {
            return porDefecto;
        }
        Object valor = seccion.get(ruta);
        return switch (valor) {
            case null -> porDefecto;
            case Collection<?> coleccion when coleccion.isEmpty() -> Optional.empty();
            default -> Optional.of(valor.toString()).filter(texto -> !texto.isBlank() && !texto.equals("[]"));
        };
    }

    private Optional<AjustesDeSonido> leerSonido(ConfigurationSection seccion, Optional<AjustesDeSonido> porDefecto) {
        if (!seccion.contains("sound")) {
            return porDefecto;
        }
        ConfigurationSection sonido = seccion.getConfigurationSection("sound");
        if (sonido == null) {
            return Optional.empty();
        }
        return leerTextoOpcional(sonido, "name", Optional.empty())
                .flatMap(this::convertirEnClave)
                .map(clave -> new AjustesDeSonido(
                        clave,
                        (float) Math.max(0.0, sonido.getDouble("volume", 1.0)),
                        (float) Math.clamp(sonido.getDouble("pitch", 1.0), 0.5, 2.0),
                        Math.max(0, sonido.getInt("delay-ms", 0))));
    }

    private Optional<Key> convertirEnClave(String texto) {
        try {
            return Optional.of(Key.key(texto.toLowerCase()));
        } catch (InvalidKeyException error) {
            registro.warning("Sonido invalido '" + texto + "': se desactiva el sonido.");
            return Optional.empty();
        }
    }

    private Optional<AjustesDeAnimacion> leerAnimacion(ConfigurationSection seccion, Optional<AjustesDeAnimacion> porDefecto) {
        if (seccion.contains("animation")) {
            return leerTextoOpcional(seccion, "animation", Optional.empty())
                    .filter(this::esGifValido)
                    .map(gif -> new AjustesDeAnimacion(gif, leerDuracion(seccion)));
        }
        if (seccion.contains("animation-duration") && porDefecto.isPresent()) {
            return Optional.of(new AjustesDeAnimacion(porDefecto.get().archivoGif(), leerDuracion(seccion)));
        }
        return porDefecto;
    }

    private boolean esGifValido(String nombre) {
        boolean valido = AjustesDeAnimacion.esNombreValido(nombre);
        if (!valido) {
            registro.warning("Nombre de animacion invalido '" + nombre + "': se desactiva la animacion.");
        }
        return valido;
    }

    private OptionalLong leerDuracion(ConfigurationSection seccion) {
        Object valor = seccion.get("animation-duration");
        if (valor instanceof Number numero && numero.longValue() > 0) {
            return OptionalLong.of(numero.longValue());
        }
        boolean esAutomatica = valor == null || "auto".equalsIgnoreCase(valor.toString().trim());
        if (!esAutomatica) {
            registro.warning("animation-duration invalido '" + valor + "': se usa la duracion del GIF.");
        }
        return OptionalLong.empty();
    }
}
