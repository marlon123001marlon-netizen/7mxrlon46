package de.mxrlon.gui;

import de.mxrlon.Config;
import de.mxrlon.WorldFx;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class EffectScreen extends BaseScreen {
    private final boolean kill;

    public EffectScreen(Screen parent, boolean kill) {
        super(kill ? "Kill Effects" : "Mace Effects", parent);
        this.kill = kill;
        large(Icon.item(kill ? Items.NETHERITE_SWORD : Items.MACE),
                kill ? "Wenn du jemanden tötest" : "Wenn du mit der Mace triffst");
    }

    @Override
    protected void init() {
        super.init();
        Config.Fx fx = kill ? Config.data.killFx : Config.data.maceFx;
        toggle(kill ? "Kill Effects" : "Mace Effects", () -> fx.on, () -> fx.on = !fx.on);
        Item[] icons = {Items.LIGHTNING_ROD, Items.GLOWSTONE_DUST, Items.WIND_CHARGE, Items.END_ROD,
                Items.COBBLESTONE, Items.FIREWORK_ROCKET};
        for (int i = 0; i < WorldFx.TYPES.size(); i++) {
            String type = WorldFx.TYPES.get(i);
            addRenderableWidget(new FlatButton(left + 14, top + 44 + i * 32, 188, 28,
                    () -> type + ": " + (fx.types.contains(type) ? "an" : "aus"), () -> {
                if (!fx.types.remove(type)) fx.types.add(type);
            }).icon(Icon.item(icons[i])));
        }
        colorPicker(left + 230, top + 62, () -> fx.color, v -> fx.color = v);
        addRenderableWidget(new Slider(left + 230, top + 114, 190, "Größe", 0.3f, 3f,
                () -> fx.size, v -> fx.size = v));
        addRenderableWidget(new Slider(left + 230, top + 146, 190, "Dauer", 0.3f, 3f,
                () -> fx.time, v -> fx.time = v));
        addRenderableWidget(new FlatButton(left + 230, top + 194, 190, 28, () -> "Im Spiel testen", () -> {
            minecraft.setScreen(null);
            WorldFx.preview(fx);
        }).icon(Icon.item(Items.SPYGLASS)));
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, Ui.text("Farbe"), left + 230, top + 48, GRAY);
    }
}
