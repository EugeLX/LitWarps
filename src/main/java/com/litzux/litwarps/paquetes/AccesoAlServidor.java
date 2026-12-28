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
package com.litzux.litwarps.paquetes;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class AccesoAlServidor {

    private final Method obtenerJugadorDelServidor;
    private final Field campoDeConexion;
    private final Method enviarPaquete;

    private AccesoAlServidor() throws ReflectiveOperationException {
        Class<?> jugadorCraft = Class.forName(Bukkit.getServer().getClass().getPackageName() + ".entity.CraftPlayer");
        obtenerJugadorDelServidor = jugadorCraft.getMethod("getHandle");
        campoDeConexion = obtenerJugadorDelServidor.getReturnType().getField("connection");
        enviarPaquete = campoDeConexion.getType().getMethod("send", Class.forName("net.minecraft.network.protocol.Packet"));
    }

    public static AccesoAlServidor crear(Logger registro) {
        try {
            return new AccesoAlServidor();
        } catch (ReflectiveOperationException | RuntimeException error) {
            registro.log(Level.WARNING, "No se pudo acceder a los paquetes del servidor; "
                    + "se desactivan el ocultado de inventario y el bloqueo de camara.", error);
            return null;
        }
    }

    public Object jugadorDelServidor(Player jugador) throws ReflectiveOperationException {
        return obtenerJugadorDelServidor.invoke(jugador);
    }

    public void enviar(Player jugador, Object paquete) throws ReflectiveOperationException {
        enviarPaquete.invoke(campoDeConexion.get(jugadorDelServidor(jugador)), paquete);
    }
}
