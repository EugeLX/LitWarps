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
package com.litzux.litwarps.persistencia;

import com.litzux.litwarps.configuracion.ConfiguracionDelPlugin;
import com.litzux.litwarps.configuracion.LectorDeAjustes;
import com.litzux.litwarps.configuracion.VersionDeConfiguracion;
import com.litzux.litwarps.modelo.AjustesDeTeletransporte;
import com.litzux.litwarps.modelo.PosicionGuardada;
import com.litzux.litwarps.modelo.Spawn;
import com.litzux.litwarps.modelo.Warp;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;

public final class AlmacenDeDestinos {

    private static final Set<String> CLAVES_DE_POSICION = Set.of("world", "x", "y", "z", "yaw", "pitch");
    private static final String SECCION_SPAWN = "spawn";
    private static final String SECCION_PRIMER_SPAWN = "first-spawn";

    private final Path archivoDeWarps;
    private final Path archivoDeSpawns;
    private final LectorDeAjustes lectorDeAjustes;
    private final Logger registro;

    public AlmacenDeDestinos(Path archivoDeWarps, Path archivoDeSpawns, LectorDeAjustes lectorDeAjustes, Logger registro) {
        this.archivoDeWarps = archivoDeWarps;
        this.archivoDeSpawns = archivoDeSpawns;
        this.lectorDeAjustes = lectorDeAjustes;
        this.registro = registro;
    }

    public CatalogoDeDestinos leer(ConfiguracionDelPlugin configuracion) {
        YamlConfiguration spawns = cargar(archivoDeSpawns);
        Optional<Spawn> spawn = leerSpawn(spawns, SECCION_SPAWN, configuracion.spawn().nombreVisibleDelSpawn(), configuracion);
        Optional<Spawn> primerSpawn = leerSpawn(spawns, SECCION_PRIMER_SPAWN, configuracion.spawn().nombreVisibleDelPrimerSpawn(), configuracion);
        return CatalogoDeDestinos.crear(spawn, primerSpawn, leerWarps(cargar(archivoDeWarps), configuracion));
    }

    public String serializarWarps(CatalogoDeDestinos catalogo) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.options().header("Warps. Edit this file and run /litwarps reload to apply the changes.\n"
                + "Each warp also accepts any teleport option (delay-seconds, title-finish, sound...).\n"
                + "Do not edit config-ver.");
        yaml.set(VersionDeConfiguracion.CLAVE, VersionDeConfiguracion.ACTUAL);
        for (Warp warp : catalogo.warpsPorClave().values()) {
            ConfigurationSection seccion = yaml.createSection(warp.nombre());
            escribirPosicion(seccion, warp.posicion());
            warp.ajustesPropios().forEach(seccion::set);
        }
        return yaml.saveToString();
    }

    public String serializarSpawns(CatalogoDeDestinos catalogo) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.options().header("Spawn locations. Use /setspawn and /setfirstspawn instead of editing them by hand.\n"
                + "Do not edit config-ver.");
        yaml.set(VersionDeConfiguracion.CLAVE, VersionDeConfiguracion.ACTUAL);
        catalogo.spawn().ifPresent(spawn -> escribirPosicion(yaml.createSection(SECCION_SPAWN), spawn.posicion()));
        catalogo.primerSpawn().ifPresent(spawn -> escribirPosicion(yaml.createSection(SECCION_PRIMER_SPAWN), spawn.posicion()));
        return yaml.saveToString();
    }

    public Warp construirWarp(String nombre, PosicionGuardada posicion, Map<String, Object> ajustesPropios,
                              AjustesDeTeletransporte ajustesBase) {
        MemoryConfiguration propios = new MemoryConfiguration();
        ajustesPropios.forEach(propios::set);
        AjustesDeTeletransporte resueltos = lectorDeAjustes.leer(propios, ajustesBase);
        return new Warp(nombre, posicion, Map.copyOf(ajustesPropios), resueltos);
    }

    private Optional<Spawn> leerSpawn(YamlConfiguration yaml, String ruta, String nombreVisible, ConfiguracionDelPlugin configuracion) {
        return leerPosicion(yaml.getConfigurationSection(ruta), ruta)
                .map(posicion -> new Spawn(nombreVisible, posicion, configuracion.spawn().ajustes()));
    }

    private List<Warp> leerWarps(YamlConfiguration yaml, ConfiguracionDelPlugin configuracion) {
        List<Warp> warps = new ArrayList<>();
        for (String nombre : yaml.getKeys(false)) {
            ConfigurationSection seccion = yaml.getConfigurationSection(nombre);
            if (nombre.equals(VersionDeConfiguracion.CLAVE)) {
                continue;
            }
            if (seccion == null || !Warp.esNombreValido(nombre)) {
                registro.warning("Se ignora la entrada invalida '" + nombre + "' en " + archivoDeWarps.getFileName());
                continue;
            }
            leerPosicion(seccion, nombre).ifPresent(posicion -> warps.add(
                    construirWarp(nombre, posicion, extraerAjustesPropios(seccion), configuracion.ajustesBaseDeWarps())));
        }
        return warps;
    }

    private Map<String, Object> extraerAjustesPropios(ConfigurationSection seccion) {
        Map<String, Object> propios = new HashMap<>();
        for (Map.Entry<String, Object> entrada : seccion.getValues(true).entrySet()) {
            boolean esPosicion = CLAVES_DE_POSICION.contains(entrada.getKey());
            if (!esPosicion && !(entrada.getValue() instanceof ConfigurationSection)) {
                propios.put(entrada.getKey(), entrada.getValue());
            }
        }
        return propios;
    }

    private Optional<PosicionGuardada> leerPosicion(ConfigurationSection seccion, String nombre) {
        if (seccion == null) {
            return Optional.empty();
        }
        String mundo = seccion.getString("world");
        double x = seccion.getDouble("x", Double.NaN);
        double y = seccion.getDouble("y", Double.NaN);
        double z = seccion.getDouble("z", Double.NaN);
        boolean completa = mundo != null && Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z);
        if (!completa) {
            registro.warning("Posicion incompleta o invalida para '" + nombre + "': se ignora.");
            return Optional.empty();
        }
        return Optional.of(new PosicionGuardada(mundo, x, y, z,
                (float) seccion.getDouble("yaw", 0.0), (float) seccion.getDouble("pitch", 0.0)));
    }

    private void escribirPosicion(ConfigurationSection seccion, PosicionGuardada posicion) {
        seccion.set("world", posicion.mundo());
        seccion.set("x", posicion.x());
        seccion.set("y", posicion.y());
        seccion.set("z", posicion.z());
        seccion.set("yaw", (double) posicion.yaw());
        seccion.set("pitch", (double) posicion.pitch());
    }

    private YamlConfiguration cargar(Path archivo) {
        return Files.exists(archivo) ? YamlConfiguration.loadConfiguration(archivo.toFile()) : new YamlConfiguration();
    }
}
