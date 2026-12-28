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

import com.litzux.litwarps.paquetes.AccesoAlServidor;
import org.bukkit.entity.Player;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class OcultadorDeInventario {

    private final AccesoAlServidor acceso;
    private final Logger registro;
    private boolean disponible;
    private Field campoDeMenu;
    private Field campoDeIdentificador;
    private Field campoDeSlots;
    private Method obtenerIdDeEstado;
    private Constructor<?> constructorDelPaquete;
    private Object itemVacio;

    public OcultadorDeInventario(AccesoAlServidor acceso, Logger registro) {
        this.acceso = acceso;
        this.registro = registro;
        if (acceso != null) {
            prepararAccesoAlMenu();
        }
    }

    public void ocultar(Player jugador) {
        if (!disponible) {
            return;
        }
        try {
            enviarContenidoVacio(jugador);
        } catch (ReflectiveOperationException | RuntimeException error) {
            disponible = false;
            registro.log(Level.WARNING, "Fallo el ocultado de inventario; se desactiva hasta reiniciar.", error);
        }
    }

    private void prepararAccesoAlMenu() {
        try {
            campoDeMenu = Class.forName("net.minecraft.world.entity.player.Player").getField("containerMenu");
            Class<?> menu = Class.forName("net.minecraft.world.inventory.AbstractContainerMenu");
            campoDeIdentificador = menu.getField("containerId");
            campoDeSlots = menu.getField("slots");
            obtenerIdDeEstado = menu.getMethod("getStateId");
            Class<?> item = Class.forName("net.minecraft.world.item.ItemStack");
            itemVacio = item.getField("EMPTY").get(null);
            constructorDelPaquete = Class.forName("net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket")
                    .getConstructor(int.class, int.class, List.class, item);
            disponible = true;
        } catch (ReflectiveOperationException | RuntimeException error) {
            registro.log(Level.WARNING, "No se pudo preparar el ocultado de inventario; "
                    + "los items seran visibles en el menu.", error);
        }
    }

    private void enviarContenidoVacio(Player jugador) throws ReflectiveOperationException {
        Object menu = campoDeMenu.get(acceso.jugadorDelServidor(jugador));
        int cantidadDeSlots = ((List<?>) campoDeSlots.get(menu)).size();
        List<Object> vacios = new ArrayList<>(Collections.nCopies(cantidadDeSlots, itemVacio));
        acceso.enviar(jugador, constructorDelPaquete.newInstance(
                campoDeIdentificador.getInt(menu), obtenerIdDeEstado.invoke(menu), vacios, itemVacio));
    }
}
