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

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PantallaDeDialogo implements PantallaDeAnimacion {

    private static final int ANCHO_DEL_CUERPO = 1024;
    private static final int ANCHO_DEL_BOTON = 150;

    private final Map<Integer, Dialog> dialogosPorFotograma = new HashMap<>();
    private boolean mostrada;

    @Override
    public void mostrar(Player jugador, Animacion animacion, int fotograma, boolean cubrir) {
        jugador.showDialog(dialogosPorFotograma.computeIfAbsent(fotograma, f -> crearDialogo(animacion, f, cubrir)));
        mostrada = true;
    }

    @Override
    public boolean estaAbierta(Player jugador) {
        return mostrada;
    }

    @Override
    public void cerrar(Player jugador) {
        if (mostrada) {
            jugador.closeDialog();
            mostrada = false;
        }
    }

    @Override
    public boolean requiereOcultarInventario() {
        return false;
    }

    private Dialog crearDialogo(Animacion animacion, int fotograma, boolean cubrir) {
        Component glifo = GlifoDeFotograma.componer(animacion, fotograma, cubrir);
        Component glifoDeBoton = GlifoDeFotograma.componerParaBoton(animacion, fotograma, cubrir);
        DialogBase base = DialogBase.builder(Component.empty())
                .canCloseWithEscape(false)
                .pause(false)
                .afterAction(DialogBase.DialogAfterAction.NONE)
                .body(List.of(DialogBody.plainMessage(glifo, ANCHO_DEL_CUERPO)))
                .build();
        ActionButton boton = ActionButton.create(glifoDeBoton, null, ANCHO_DEL_BOTON, null);
        return Dialog.create(fabrica -> fabrica.empty().base(base).type(DialogType.notice(boton)));
    }
}
