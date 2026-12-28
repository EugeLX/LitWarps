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
package com.litzux.litwarps;

import com.litzux.litwarps.animacion.FuenteDeGifs;
import com.litzux.litwarps.animacion.GestorDeAnimaciones;
import com.litzux.litwarps.animacion.OcultadorDeInventario;
import com.litzux.litwarps.comandos.RegistroDeComandos;
import com.litzux.litwarps.configuracion.CargadorDeArchivosYaml;
import com.litzux.litwarps.configuracion.ConfiguracionActual;
import com.litzux.litwarps.configuracion.LectorDeAjustes;
import com.litzux.litwarps.configuracion.LectorDeConfiguracion;
import com.litzux.litwarps.configuracion.Mensajes;
import com.litzux.litwarps.eventos.EscuchaDeAnimacion;
import com.litzux.litwarps.eventos.EscuchaDeIngreso;
import com.litzux.litwarps.eventos.EscuchaDeReaparicion;
import com.litzux.litwarps.paquetes.AccesoAlServidor;
import com.litzux.litwarps.paquetes.MascaraDeReloj;
import com.litzux.litwarps.paquetes.PaquetesDeCamara;
import com.litzux.litwarps.persistencia.AlmacenDeDestinos;
import com.litzux.litwarps.persistencia.RepositorioDeDestinos;
import com.litzux.litwarps.recarga.RecargadorDeConfiguracion;
import com.litzux.litwarps.teletransporte.AvisosDeTeletransporte;
import com.litzux.litwarps.teletransporte.ContextoDeTeletransporte;
import com.litzux.litwarps.teletransporte.ProteccionTemporal;
import com.litzux.litwarps.teletransporte.ServicioDeTeletransporte;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public final class LitWarpsPlugin extends JavaPlugin {

    private ExecutorService ejecutorDeGuardado;
    private ExecutorService ejecutorDeAnimaciones;
    private RepositorioDeDestinos repositorio;
    private ServicioDeTeletransporte servicio;

    @Override
    public void onEnable() {
        Path carpeta = getDataFolder().toPath();
        var archivos = new CargadorDeArchivosYaml(this);
        Banner.mostrar(getServer().getConsoleSender());
        getLogger().setLevel(archivos.cargar("config.yml").getBoolean("debug", false) ? Level.ALL : Level.OFF);
        archivos.copiarSiNoExiste("spawn.yml");
        archivos.copiarSiNoExiste("warps.yml");
        crearCarpetas(carpeta);
        ejecutorDeGuardado = crearEjecutor("LitWarps-Guardado");
        ejecutorDeAnimaciones = crearEjecutor("LitWarps-Animaciones");

        var configuracion = new ConfiguracionActual();
        var mensajes = new Mensajes();
        var lectorDeAjustes = new LectorDeAjustes(getLogger());
        var almacen = new AlmacenDeDestinos(carpeta.resolve("warps.yml"), carpeta.resolve("spawn.yml"), lectorDeAjustes, getLogger());
        repositorio = new RepositorioDeDestinos(almacen, configuracion, carpeta.resolve("warps.yml"),
                carpeta.resolve("spawn.yml"), ejecutorDeGuardado, getLogger());
        var animaciones = new GestorDeAnimaciones(new FuenteDeGifs(carpeta.resolve("animaciones")),
                ejecutorDeAnimaciones, carpeta.resolve("texturepack"), getLogger());
        var acceso = AccesoAlServidor.crear(getLogger());
        var proteccion = new ProteccionTemporal(this);
        servicio = new ServicioDeTeletransporte(new ContextoDeTeletransporte(this, configuracion, mensajes, animaciones,
                proteccion, new AvisosDeTeletransporte(mensajes), new OcultadorDeInventario(acceso, getLogger()), new PaquetesDeCamara(acceso, getLogger()), new MascaraDeReloj(acceso, getLogger())));
        var recargador = new RecargadorDeConfiguracion(this, archivos,
                new LectorDeConfiguracion(lectorDeAjustes), configuracion, mensajes, repositorio, animaciones);

        new RegistroDeComandos(this, mensajes, repositorio, servicio, recargador, animaciones).registrar();
        registrarEscuchas(configuracion, proteccion);
        recargador.cargarAlIniciar();
    }

    @Override
    public void onDisable() {
        if (servicio != null) {
            servicio.cancelarTodas();
        }
        if (repositorio != null) {
            repositorio.esperarGuardadosPendientes();
        }
        detener(ejecutorDeGuardado);
        detener(ejecutorDeAnimaciones);
    }

    private void registrarEscuchas(ConfiguracionActual configuracion, ProteccionTemporal proteccion) {
        var gestor = getServer().getPluginManager();
        gestor.registerEvents(new EscuchaDeIngreso(this, configuracion, repositorio, servicio, proteccion), this);
        gestor.registerEvents(new EscuchaDeReaparicion(configuracion, repositorio), this);
        gestor.registerEvents(new EscuchaDeAnimacion(servicio), this);
    }

    private void crearCarpetas(Path carpeta) {
        try {
            Files.createDirectories(carpeta.resolve("animaciones"));
        } catch (java.io.IOException error) {
            getLogger().warning("No se pudo crear la carpeta de animaciones: " + error.getMessage());
        }
    }

    private ExecutorService crearEjecutor(String nombre) {
        ThreadFactory fabrica = tarea -> {
            Thread hilo = new Thread(tarea, nombre);
            hilo.setDaemon(true);
            return hilo;
        };
        return Executors.newSingleThreadExecutor(fabrica);
    }

    private void detener(ExecutorService ejecutor) {
        if (ejecutor == null) {
            return;
        }
        ejecutor.shutdown();
        try {
            ejecutor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        }
    }
}
