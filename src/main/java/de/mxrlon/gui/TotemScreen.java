package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import de.mxrlon.Totem;
import de.mxrlon.TotemStyle;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TotemScreen extends BaseScreen {
    public TotemScreen(Screen parent) {
        super("Totem Pop", parent);
        large(Icon.item(Items.TOTEM_OF_UNDYING), "Größe, Partikel und Sound");
    }

    @Override
    protected void init() {
        super.init();
        var d = Config.data;
        toggle("Totem Pop", () -> d.popSize > 0f, () -> d.popSize = d.popSize > 0f ? 0f : 1f);
        addRenderableWidget(new Slider(left + 16, top + 48, 150, "Pop-Größe (0 = aus)", 0f, 2f, () -> d.popSize, v -> d.popSize = v));
        addRenderableWidget(new Slider(left + 16, top + 80, 150, "Höhe", -1f, 1f, () -> d.popY, v -> d.popY = v));
        addRenderableWidget(new Slider(left + 16, top + 112, 150, "Seite", -1f, 1f, () -> d.popX, v -> d.popX = v));
        addRenderableWidget(new Slider(left + 16, top + 144, 150, "Partikel-Größe", 0.1f, 3f,
                () -> d.particleSize, v -> d.particleSize = v));
        addRenderableWidget(new FlatButton(left + 16, top + 180, 150, 22, () -> "Im Spiel testen", () -> {
            var effects = Totem.renderer;
            minecraft.setScreen(null);
            if (effects != null) effects.displayItemActivation(new ItemStack(Items.TOTEM_OF_UNDYING), RandomSource.create());
            if (minecraft.player != null) {
                minecraft.particleEngine.createTrackingEmitter(minecraft.player, ParticleTypes.TOTEM_OF_UNDYING, 30);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(TotemStyle.sound(), 1f, 0.8f));
            }
        }).icon(Icon.item(Items.TOTEM_OF_UNDYING)));
        addRenderableWidget(new FlatButton(left + 16, top + 214, 150, 22, () -> "Zurücksetzen", () -> {
            d.popSize = 1f;
            d.popX = 0f;
            d.popY = 0f;
            d.particleSize = 1f;
            d.particleColor = 0;
            d.particleShape = 0;
            d.totemSound = 0;
        }));
        addRenderableWidget(new FlatButton(left + 186, top + 122, 240, 22,
                () -> "Eigene Partikel ausblenden: " + (d.hideOwnPop ? "an" : "aus"),
                () -> d.hideOwnPop = !d.hideOwnPop));
        for (int i = 0; i < TotemStyle.COLORS.length; i++) {
            int index = i;
            FlatButton swatch = new FlatButton(left + 185 + i * 22, top + 150, 20, 20, () -> "",
                    () -> d.particleColor = index).icon((g, x, y) -> {
                int rgb = TotemStyle.COLORS[index];
                if (d.particleColor == index) Ui.round(g, x - 8, y - 8, 16, 16, 8, 0xFFFFFFFF);
                if (rgb == -1) {
                    Ui.round(g, x - 6, y - 6, 12, 12, 6, 0xFFFF4B9A);
                    g.fill(x - 4, y - 2, x + 4, y + 1, 0xFFFFE23D);
                    g.fill(x - 4, y + 1, x + 4, y + 4, 0xFF3D9BFF);
                } else Ui.round(g, x - 6, y - 6, 12, 12, 6, 0xFF000000 | rgb);
            });
            swatch.setTooltip(Tooltip.create(Ui.text(TotemStyle.COLOR_NAMES.get(i))));
            addRenderableWidget(swatch);
        }
        String[] shapeNames = {"Original", "Stern", "Herz", "Funke", "Schneeflocke", "Krone", "Note"};
        for (int i = 0; i < TotemStyle.SHAPES.size(); i++) {
            int index = i;
            FlatButton shape = new FlatButton(left + 186 + i * 35, top + 180, 30, 24, () -> "",
                    () -> d.particleShape = index).icon((g, x, y) -> {
                if (d.particleShape == index) Ui.round(g, x - 11, y - 10, 22, 20, 6, 0x60FFFFFF);
                drawShape(g, index, x - 7, y - 7, 14, 0xFFFFFFFF);
            });
            shape.setTooltip(Tooltip.create(Ui.text(shapeNames[i])));
            addRenderableWidget(shape);
        }
        addRenderableWidget(new FlatButton(left + 186, top + 212, 240, 22,
                () -> "Pop-Sound · " + TotemStyle.SOUND_NAMES.get(
                        TotemStyle.index(d.totemSound, TotemStyle.SOUND_NAMES.size())),
                () -> {
                    d.totemSound = TotemStyle.index(d.totemSound + 1, TotemStyle.SOUND_NAMES.size());
                    minecraft.getSoundManager().play(SimpleSoundInstance.forUI(TotemStyle.sound(), 1f, 0.8f));
                }).icon(Icon.item(Items.NOTE_BLOCK)));
    }

    private static void drawShape(GuiGraphics g, int shape, int x, int y, int size, int color) {
        if (shape == 0) Ui.round(g, x + 1, y + 1, size - 2, size - 2, size / 2, color);
        else g.blit(RenderPipelines.GUI_TEXTURED, TotemStyle.texture(shape), x, y, 0f, 0f,
                size, size, 16, 16, 16, 16, color);
    }

    @Override
    protected void renderContent(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY) {
        var d = Config.data;
        Ui.panel(g, left + 8, top + 40, 166, 202);
        Ui.panel(g, left + 180, top + 40, 252, 202);
        g.drawString(font, Ui.text("Pop " + Math.round(d.popSize * 100) + " %"), left + 188, top + 46, GRAY);
        g.enableScissor(left + 181, top + 56, left + 431, top + 120);
        if (d.popSize > 0f) {
            g.pose().pushMatrix();
            g.pose().translate(left + 306 + d.popX * 80, top + 87 - d.popY * 20);
            g.pose().scale(2.5f * d.popSize, 2.5f * d.popSize);
            g.renderItem(new ItemStack(Items.TOTEM_OF_UNDYING), -8, -8);
            g.pose().popMatrix();
        }
        // Vorschau der Partikel in gewählter Farbe, Form und Größe
        int shape = TotemStyle.index(d.particleShape, TotemStyle.SHAPES.size());
        int choice = TotemStyle.index(d.particleColor, TotemStyle.COLORS.length);
        long now = net.minecraft.util.Util.getMillis();
        int size = Math.max(3, Math.round(8 * d.particleSize));
        for (int i = 0; i < 14; i++) {
            float age = (now + i * 137L) % 1400 / 1400f;
            double angle = i * 2.4;
            int px = left + 306 + (int) (Math.cos(angle) * age * 115) - size / 2;
            int py = top + 87 + (int) (Math.sin(angle) * age * 45 + age * age * 20) - size / 2;
            int rgb = TotemStyle.COLORS[choice];
            if (rgb == -1) rgb = net.minecraft.util.Mth.hsvToRgb(i / 14f, 0.75f, 1f);
            drawShape(g, shape, px, py, size, ((int) (255 * (1 - age)) << 24) | rgb);
        }
        g.disableScissor();
    }
}
