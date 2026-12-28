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
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import org.bukkit.Location;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class PaquetesDeCamara {

    private static final double ALTURA_DE_OJOS_DEL_SOPORTE = 1.7325;

    private final AccesoAlServidor acceso;
    private final Logger registro;
    private boolean disponible;
    private Constructor<?> constructorDeCamara;
    private Constructor<?> constructorDeEventoDeJuego;
    private Object tipoCambioDeModo;
    private boolean anclajeFalsoDisponible;
    private Object tipoDeSoporte;
    private Object movimientoNulo;
    private Constructor<?> constructorDeAlta;
    private Constructor<?> constructorDeRetiro;
    private Constructor<?> constructorDeBufer;
    private Constructor<?> constructorDeCamaraPorId;
    private Method crearBufer;
    private Method escribirEntero;

    public PaquetesDeCamara(AccesoAlServidor acceso, Logger registro) {
        this.acceso = acceso;
        this.registro = registro;
        if (acceso != null) {
            prepararPaquetes();
        }
    }

    public boolean estaDisponible() {
        return disponible;
    }

    public void mostrarComoEspectador(Player jugador) {
        enviarModo(jugador, GameMode.SPECTATOR);
    }

    public void restaurarModo(Player jugador) {
        enviarModo(jugador, jugador.getGameMode());
        jugador.setAllowFlight(jugador.getAllowFlight());
    }

    public void restaurarCamara(Player jugador) {
        ejecutar(() -> acceso.enviar(jugador, constructorDeCamara.newInstance(acceso.jugadorDelServidor(jugador))));
    }

    private void enviarModo(Player jugador, GameMode modo) {
        ejecutar(() -> acceso.enviar(jugador, constructorDeEventoDeJuego.newInstance(tipoCambioDeModo, (float) identificadorDe(modo))));
    }

    private int identificadorDe(GameMode modo) {
        return switch (modo) {
            case SURVIVAL -> 0;
            case CREATIVE -> 1;
            case ADVENTURE -> 2;
            case SPECTATOR -> 3;
        };
    }

    @FunctionalInterface
    private interface EnvioDePaquete {
        void enviar() throws ReflectiveOperationException;
    }

    private void ejecutar(EnvioDePaquete envio) {
        if (!disponible) {
            return;
        }
        try {
            envio.enviar();
        } catch (ReflectiveOperationException | RuntimeException error) {
            disponible = false;
            registro.log(Level.WARNING, "Fallo el bloqueo de camara por paquetes; se desactiva hasta reiniciar.", error);
        }
    }

    private void prepararPaquetes() {
        try {
            Class<?> entidad = Class.forName("net.minecraft.world.entity.Entity");
            constructorDeCamara = Class.forName("net.minecraft.network.protocol.game.ClientboundSetCameraPacket")
                    .getConstructor(entidad);
            Class<?> eventoDeJuego = Class.forName("net.minecraft.network.protocol.game.ClientboundGameEventPacket");
            Class<?> tipo = Class.forName(eventoDeJuego.getName() + "$Type");
            tipoCambioDeModo = eventoDeJuego.getField("CHANGE_GAME_MODE").get(null);
            constructorDeEventoDeJuego = eventoDeJuego.getConstructor(tipo, float.class);
            disponible = true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            registro.log(Level.WARNING, "No se pudieron preparar los paquetes de camara.", error);
            return;
        }
        prepararAnclajeFalso();
    }

    public boolean anclajeFalsoDisponible() {
        return disponible && anclajeFalsoDisponible;
    }

    public int nuevoIdentificadorDeEntidad(World mundo) {
        return Bukkit.getUnsafe().nextEntityId(mundo);
    }

    public boolean mostrarAnclajeFalso(Player jugador, int identificador, Location ojos) {
        return ejecutarAnclaje(() -> acceso.enviar(jugador, constructorDeAlta.newInstance(
                identificador, UUID.randomUUID(), ojos.getX(), ojos.getY() - ALTURA_DE_OJOS_DEL_SOPORTE, ojos.getZ(),
                ojos.getPitch(), ojos.getYaw(), tipoDeSoporte, 0, movimientoNulo, (double) ojos.getYaw())));
    }

    public boolean fijarCamaraEnAnclajeFalso(Player jugador, int identificador) {
        return ejecutarAnclaje(() -> {
            Object bufer = constructorDeBufer.newInstance(crearBufer.invoke(null));
            escribirEntero.invoke(bufer, identificador);
            acceso.enviar(jugador, constructorDeCamaraPorId.newInstance(bufer));
        });
    }

    public void retirarAnclajeFalso(Player jugador, int identificador) {
        ejecutarAnclaje(() -> acceso.enviar(jugador, constructorDeRetiro.newInstance((Object) new int[]{identificador})));
    }

    private boolean ejecutarAnclaje(EnvioDePaquete envio) {
        if (!anclajeFalsoDisponible()) {
            return false;
        }
        try {
            envio.enviar();
            return true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            anclajeFalsoDisponible = false;
            registro.log(Level.WARNING, "Fallo el ancla por paquetes; el bloqueo de camara queda desactivado (no se crea ninguna entidad real).", error);
            return false;
        }
    }

    private Object convertirTipoDeEntidad(EntityType tipo) throws ReflectiveOperationException {
        Class<?> conversor = Class.forName(Bukkit.getServer().getClass().getPackageName() + ".entity.CraftEntityType");
        return conversor.getMethod("bukkitToMinecraft", EntityType.class).invoke(null, tipo);
    }

    private void prepararAnclajeFalso() {
        try {
            tipoDeSoporte = convertirTipoDeEntidad(EntityType.ARMOR_STAND);
            movimientoNulo = Class.forName("net.minecraft.world.phys.Vec3").getField("ZERO").get(null);
            constructorDeAlta = Arrays.stream(Class.forName("net.minecraft.network.protocol.game.ClientboundAddEntityPacket").getConstructors())
                    .filter(c -> c.getParameterCount() == 11 && c.getParameterTypes()[0] == int.class && c.getParameterTypes()[1] == UUID.class)
                    .findFirst().orElseThrow(() -> new NoSuchMethodException("ClientboundAddEntityPacket de 11 parametros"));
            Class<?> buferDelJuego = Class.forName("net.minecraft.network.FriendlyByteBuf");
            constructorDeBufer = buferDelJuego.getConstructor(Class.forName("io.netty.buffer.ByteBuf"));
            crearBufer = Class.forName("io.netty.buffer.Unpooled").getMethod("buffer");
            escribirEntero = buferDelJuego.getMethod("writeVarInt", int.class);
            constructorDeCamaraPorId = Class.forName("net.minecraft.network.protocol.game.ClientboundSetCameraPacket")
                    .getDeclaredConstructor(buferDelJuego);
            constructorDeCamaraPorId.setAccessible(true);
            constructorDeRetiro = Class.forName("net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket")
                    .getConstructor(int[].class);
            anclajeFalsoDisponible = true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            registro.log(Level.INFO, "Ancla por paquetes no disponible en esta version; el bloqueo de camara queda desactivado (no se crea ninguna entidad real).", error);
        }
    }
}
