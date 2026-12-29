package de.mxrlon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import java.util.List;

/** Auswahlmöglichkeiten für den Totem-Pop: Farbe, Form und Sound. */
public class TotemStyle {
    // Index 0 = Original; -1 bei den Farben = Regenbogen (letzter Eintrag)
    public static final List<String> COLOR_NAMES = List.of("Original", "Rot", "Orange", "Gelb", "Grün",
            "Türkis", "Blau", "Lila", "Pink", "Weiß", "Bunt");
    public static final int[] COLORS = {0x8FD94A, 0xFF3B3B, 0xFF8C1A, 0xFFE23D, 0x3BE36A,
            0x2EE6D6, 0x3D7BFF, 0xA45CFF, 0xFF5CC8, 0xFFFFFF, -1};
    public static final List<String> SHAPES = List.of("original", "star", "heart", "spark", "snow", "crown", "note");

    public static final List<String> SOUND_NAMES = List.of("Original", "Feuerwerk Knall", "Feuerwerk Funkeln",
            "Level-Up", "Glocke", "Amboss", "Donner", "Explosion", "Amethyst", "Drachenknurren", "Stumm");
    private static final String[] SOUND_IDS = {"item.totem.use", "entity.firework_rocket.large_blast",
            "entity.firework_rocket.twinkle", "entity.player.levelup", "block.bell.use", "block.anvil.land",
            "entity.lightning_bolt.thunder", "entity.generic.explode", "block.amethyst_block.chime",
            "entity.ender_dragon.growl", "intentionally_empty"};

    public static int index(int value, int size) {
        return Math.floorMod(value, size);
    }

    public static SoundEvent sound() {
        String id = SOUND_IDS[index(Config.data.totemSound, SOUND_IDS.length)];
        return SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace(id));
    }

    public static Identifier texture(int shape) {
        return Identifier.fromNamespaceAndPath("mxrlon", "textures/particle/totem_" + SHAPES.get(shape) + ".png");
    }

    public static TextureAtlasSprite sprite() {
        int shape = index(Config.data.particleShape, SHAPES.size());
        if (shape == 0) return null;
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES)
                .getSprite(Identifier.fromNamespaceAndPath("mxrlon", "totem_" + SHAPES.get(shape)));
    }
}
