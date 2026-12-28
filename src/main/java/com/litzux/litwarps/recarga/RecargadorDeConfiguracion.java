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
package com.litzux.litwarps.recarga;

import com.litzux.litwarps.animacion.GestorDeAnimaciones;
import com.litzux.litwarps.configuracion.CargadorDeArchivosYaml;
import com.litzux.litwarps.configuracion.ConfiguracionActual;
import com.litzux.litwarps.configuracion.ConfiguracionDelPlugin;
import com.litzux.litwarps.configuracion.LectorDeConfiguracion;
import com.litzux.litwarps.configuracion.Mensajes;
import com.litzux.litwarps.persistencia.RepositorioDeDestinos;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

public final class RecargadorDeConfiguracion {

    private final Plugin plugin;
    private final CargadorDeArchivosYaml archivos;
    private final LectorDeConfiguracion lector;
    private final ConfiguracionActual configuracion;
    private final Mensajes mensajes;
    private final RepositorioDeDestinos repositorio;
    private final GestorDeAnimaciones animaciones;
    private final AtomicBoolean enCurso = new AtomicBoolean(false);

    public RecargadorDeConfiguracion(Plugin plugin, CargadorDeArchivosYaml archivos, LectorDeConfiguracion lector,
                                     ConfiguracionActual configuracion, Mensajes mensajes,
                                     RepositorioDeDestinos repositorio, GestorDeAnimaciones animaciones) {
        this.plugin = plugin;
        this.archivos = archivos;
        this.lector = lector;
        this.configuracion = configuracion;
        this.mensajes = mensajes;
        this.repositorio = repositorio;
        this.animaciones = animaciones;
    }

    public void cargarAlIniciar() {
        recargar(null);
    }

    public void recargar(CommandSender solicitante) {
        if (!enCurso.compareAndSet(false, true)) {
            avisar(solicitante, "reload-in-progress", Map.of());
            return;
        }
        try {
            ConfiguracionDelPlugin nueva = leerArchivos();
            repositorio.recargarDesdeArchivos();
            animaciones.preparar(repositorio.catalogo().archivosDeAnimacionUsados(), nueva.texturePack())
                    .whenComplete((vacio, error) -> Bukkit.getScheduler().runTask(plugin, () -> terminar(solicitante, error)));
        } catch (RuntimeException error) {
            terminar(solicitante, error);
        }
    }

    private ConfiguracionDelPlugin leerArchivos() {
        mensajes.recargar(archivos.cargar("messages.yml"), mensajesPredeterminados());
        ConfiguracionDelPlugin nueva = lector.leer(archivos.cargar("config.yml"));
        configuracion.reemplazar(nueva);
        plugin.getLogger().setLevel(nueva.depuracion() ? Level.ALL : Level.OFF);
        return nueva;
    }

    private YamlConfiguration mensajesPredeterminados() {
        var recurso = plugin.getResource("messages.yml");
        return YamlConfiguration.loadConfiguration(new InputStreamReader(recurso, StandardCharsets.UTF_8));
    }

    private void terminar(CommandSender solicitante, Throwable error) {
        enCurso.set(false);
        if (error != null) {
            plugin.getLogger().log(Level.SEVERE, "Error while reloading", error);
            avisar(solicitante, "reload-failed", Map.of());
            return;
        }
        avisar(solicitante, "reload-success", Map.of("%warps%", String.valueOf(repositorio.catalogo().nombresOrdenados().size())));
    }

    private void avisar(CommandSender solicitante, String clave, Map<String, String> valores) {
        if (solicitante != null) {
            mensajes.enviar(solicitante, clave, valores);
        }
    }
}
