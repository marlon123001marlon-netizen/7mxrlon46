package de.mxrlon.gui;

import de.mxrlon.Config;
import de.mxrlon.WorldFx;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HitboxScreen extends BaseScreen {
    private static final int ROWS = 6;
    private final List<AbstractWidget> rows = new ArrayList<>();
    private String query = "";
    private int scroll;

    public HitboxScreen(Screen parent) {
        super("Custom Hitboxes", parent);
        large(Icon.item(Items.ARMOR_STAND), "Farbe, Dicke und Sichtbarkeit");
    }

    @Override
    protected void init() {
        super.init();
        rows.clear();
        var d = Config.data;
        toggle("Hitboxen", () -> d.hitbox, () -> d.hitbox = !d.hitbox);
        colorPicker(left + 18, top + 56, () -> d.hitColor, v -> d.hitColor = v);
        colorPicker(left + 18, top + 114, () -> d.hitTarget, v -> d.hitTarget = v);
        addRenderableWidget(new Slider(left + 18, top + 168, 184, "Dicke", 1f, 8f,
                () -> d.hitWidth, v -> d.hitWidth = v));
        addRenderableWidget(new FlatButton(left + 232, top + 46, 192, 22,
                () -> "Turn off all: " + (d.hitHideAll ? "an" : "aus"), () -> {
            d.hitHideAll = !d.hitHideAll;
            fill();
        }));
        EditBox search = new EditBox(font, left + 232, top + 74, 192, 16, Ui.text("Suche"));
        search.setHint(Ui.text("Suche, z. B. pearl"));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            scroll = 0;
            fill();
        });
        addRenderableWidget(search);
        fill();
    }

    private void fill() {
        rows.forEach(this::removeWidget);
        rows.clear();
        var d = Config.data;
        String q = query.toLowerCase(Locale.ROOT);
        List<EntityType<?>> list = new ArrayList<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (type.getDescription().getString().toLowerCase(Locale.ROOT).contains(q)
                    || BuiltInRegistries.ENTITY_TYPE.getKey(type).toString().contains(q)) list.add(type);
        }
        // Spieler, Perle, Kristall und Items stehen oben
        List<EntityType<?>> first = List.of(EntityType.PLAYER, EntityType.ENDER_PEARL, EntityType.END_CRYSTAL,
                EntityType.ITEM);
        list.sort(java.util.Comparator.comparingInt((EntityType<?> t) -> first.contains(t) ? first.indexOf(t) : 99)
                .thenComparing(t -> t.getDescription().getString()));
        scroll = Math.clamp(scroll, 0, Math.max(0, list.size() - ROWS));
        for (int i = 0; i < Math.min(ROWS, list.size() - scroll); i++) {
            EntityType<?> type = list.get(scroll + i);
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
            rows.add(addRenderableWidget(new FlatButton(left + 232, top + 96 + i * 24, 192, 21,
                    () -> type.getDescription().getString() + ": " + (WorldFx.shown(type) ? "an" : "aus"), () -> {
                var set = d.hitHideAll ? d.hitShown : d.hitHidden;
                if (!set.remove(id)) set.add(id);
            })));
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll -= (int) Math.signum(scrollY) * 2;
        fill();
        return true;
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, Ui.text("Normale Farbe"), left + 18, top + 43, GRAY);
        g.drawString(font, Ui.text("Farbe, wenn im Fadenkreuz und in Reichweite"), left + 18, top + 101, GRAY);
    }
}
