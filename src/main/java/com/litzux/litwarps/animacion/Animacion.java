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

import java.util.List;
import java.util.Locale;

public record Animacion(
        String archivoGif,
        String idDeRecurso,
        int[] fotogramaPorTick,
        int cantidadDeFotogramas,
        long duracionNaturalEnMs,
        int ancho,
        int alto) {

    public static final int MILISEGUNDOS_POR_TICK = 50;
    public static final int MAXIMO_DE_FOTOGRAMAS = 6000;

    public static Animacion crear(String archivoGif, LectorDeGif.MetadatosDeGif metadatos) {
        List<Integer> duracionesEnMs = metadatos.duraciones();
        if (duracionesEnMs.isEmpty() || duracionesEnMs.size() > MAXIMO_DE_FOTOGRAMAS) {
            throw new IllegalArgumentException("El GIF debe tener entre 1 y " + MAXIMO_DE_FOTOGRAMAS + " fotogramas");
        }
        long duracionTotal = duracionesEnMs.stream().mapToLong(Integer::longValue).sum();
        return new Animacion(archivoGif, idDeRecursoPara(archivoGif),
                distribuirEnTicks(duracionesEnMs, duracionTotal), duracionesEnMs.size(), duracionTotal,
                metadatos.ancho(), metadatos.alto());
    }

    public static String idDeRecursoPara(String archivoGif) {
        String sinExtension = archivoGif.substring(0, archivoGif.length() - ".gif".length());
        return sinExtension.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "_");
    }

    public static int ticksPara(long milisegundos) {
        return (int) Math.max(1, Math.ceilDiv(milisegundos, MILISEGUNDOS_POR_TICK));
    }

    public int codigoDeAspecto() {
        return (int) Math.clamp(Math.round(ancho * 32.0 / alto), 1, 255);
    }

    public int fotogramaEnTick(int tick) {
        return fotogramaPorTick[tick % fotogramaPorTick.length];
    }

    private static int[] distribuirEnTicks(List<Integer> duracionesEnMs, long duracionTotal) {
        int[] fotogramas = new int[ticksPara(duracionTotal)];
        long finDelFotograma = duracionesEnMs.getFirst();
        int fotogramaActual = 0;
        for (int tick = 0; tick < fotogramas.length; tick++) {
            long instante = (long) tick * MILISEGUNDOS_POR_TICK;
            while (instante >= finDelFotograma && fotogramaActual < duracionesEnMs.size() - 1) {
                fotogramaActual++;
                finDelFotograma += duracionesEnMs.get(fotogramaActual);
            }
            fotogramas[tick] = fotogramaActual;
        }
        return fotogramas;
    }
}
