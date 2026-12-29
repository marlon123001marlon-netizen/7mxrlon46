package de.mxrlon;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Hitboxen, Kill- und Mace-Effekte, gezeichnet mit Minecrafts eigenen Linien und Flächen. */
public class WorldFx {
    public static final List<String> TYPES = List.of("Blitz", "Aufleuchten", "Schockwelle", "Lichtsäule",
            "Krater", "Funkenregen");

    private record Running(String type, Vec3 pos, long start, long length, int color, float size,
                           int seed, ClientLevel level) {}

    private static final List<Running> ACTIVE = new ArrayList<>();
    private static final Map<LivingEntity, Long> HIT = new HashMap<>();
    private static int maceTarget = -1;
    private static long maceTime;

    public static void spawn(Config.Fx fx, Vec3 pos) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !Config.data.enabled || !fx.on) return;
        for (String type : TYPES) {
            if (!fx.types.contains(type)) continue;
            long length = (long) ((type.equals("Krater") ? 2500 : type.equals("Blitz") ? 500 : 900) * fx.time);
            ACTIVE.add(new Running(type, pos, Util.getMillis(), Math.max(100, length), fx.color, fx.size,
                    new Random().nextInt(), level));
        }
    }

    public static void preview(Config.Fx fx) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize().scale(5);
        spawn(fx, player.position().add(look));
    }

    /** Wird beim Schlag aufgerufen, der Effekt folgt erst mit der Bestätigung des Servers. */
    public static void attack(Entity target) {
        var player = Minecraft.getInstance().player;
        if (player != null && player.getMainHandItem().is(Items.MACE)) {
            maceTarget = target.getId();
            maceTime = Util.getMillis();
        }
    }

    public static void damaged(int targetId, int causeId) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || causeId != mc.player.getId() || targetId == causeId) return;
        if (!(mc.level.getEntity(targetId) instanceof LivingEntity target)) return;
        HIT.put(target, Util.getMillis());
        if (targetId == maceTarget && Util.getMillis() - maceTime < 1500) {
            spawn(Config.data.maceFx, target.position());
            maceTarget = -1;
        }
    }

    static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            long now = Util.getMillis();
            HIT.entrySet().removeIf(entry -> {
                LivingEntity target = entry.getKey();
                if (target.level() != mc.level || now - entry.getValue() > 6000) return true;
                if (!target.isDeadOrDying()) return false;
                spawn(Config.data.killFx, target.position());
                return true;
            });
        });
    }

    public static boolean shown(EntityType<?> type) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
        return Config.data.hitHideAll ? Config.data.hitShown.contains(id) : !Config.data.hitHidden.contains(id);
    }

    /** Läuft jedes Bild innerhalb von Minecrafts Gizmo-Sammler. */
    public static void render(float partial) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !Config.data.enabled) return;
        if (Config.data.hitbox) hitboxes(mc, partial);
        long now = Util.getMillis();
        ACTIVE.removeIf(fx -> fx.level() != mc.level || now - fx.start() > fx.length());
        for (Running fx : ACTIVE) effect(fx, (now - fx.start()) / (float) fx.length());
    }

    private static void hitboxes(Minecraft mc, float partial) {
        var d = Config.data;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity.isInvisible() || entity == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()
                    || entity.distanceToSqr(mc.player) > 64 * 64 || !shown(entity.getType())) continue;
            AABB box = entity.getBoundingBox().move(entity.getPosition(partial).subtract(entity.position()));
            // crosshairPickEntity ist nur gesetzt, wenn das Ziel in Reichweite unter dem Fadenkreuz ist
            int color = entity == mc.crosshairPickEntity ? d.hitTarget : d.hitColor;
            Gizmos.cuboid(box, GizmoStyle.stroke(0xFF000000 | color, d.hitWidth));
        }
    }

    private static int alpha(int color, float a) {
        return ((int) (Math.clamp(a, 0f, 1f) * 255) << 24) | (color & 0xFFFFFF);
    }

    private static Vec3 around(Vec3 c, double radius, double angle, double y) {
        return c.add(Math.cos(angle) * radius, y, Math.sin(angle) * radius);
    }

    private static void ring(Vec3 c, double inner, double outer, int color) {
        for (int i = 0; i < 32; i++) {
            double a = Math.PI * 2 * i / 32, b = Math.PI * 2 * (i + 1) / 32;
            Vec3 p1 = around(c, inner, a, 0.05), p2 = around(c, outer, a, 0.05);
            Vec3 p3 = around(c, outer, b, 0.05), p4 = around(c, inner, b, 0.05);
            // beide Seiten, damit der Ring von oben und unten sichtbar ist
            Gizmos.rect(p1, p2, p3, p4, GizmoStyle.fill(color));
            Gizmos.rect(p4, p3, p2, p1, GizmoStyle.fill(color));
        }
    }

    private static void effect(Running fx, float t) {
        Vec3 pos = fx.pos();
        float fade = 1f - t, s = fx.size();
        int color = fx.color();
        Random random = new Random(fx.seed());
        switch (fx.type()) {
            case "Blitz" -> {
                random.setSeed(fx.seed() + (Util.getMillis() - fx.start()) / 70); // flackert
                Vec3 from = pos.add(0, 12 * s, 0);
                for (int i = 1; i <= 12; i++) {
                    double spread = i == 12 ? 0 : 0.7 * s;
                    Vec3 to = pos.add((random.nextDouble() - 0.5) * spread, 12 * s * (1 - i / 12.0),
                            (random.nextDouble() - 0.5) * spread);
                    Gizmos.line(from, to, alpha(color, fade * 0.3f), 18f);
                    Gizmos.line(from, to, alpha(color, fade * 0.8f), 8f);
                    Gizmos.line(from, to, alpha(0xFFFFFF, fade), 3f);
                    if (i % 4 == 0) Gizmos.line(to, to.add(random.nextDouble() - 0.5, -0.8, random.nextDouble() - 0.5),
                            alpha(color, fade), 4f);
                    from = to;
                }
            }
            case "Aufleuchten" -> {
                for (int i = 1; i <= 3; i++) {
                    double half = (0.3 + t * 0.8) * i * 0.5 * s;
                    Vec3 mid = pos.add(0, 1, 0);
                    Gizmos.cuboid(new AABB(mid.subtract(half, half, half), mid.add(half, half, half)),
                            GizmoStyle.fill(alpha(color, fade * fade * 0.35f)));
                }
            }
            case "Schockwelle" -> {
                for (int i = 0; i < 3; i++) {
                    float local = t * 1.4f - i * 0.2f;
                    if (local <= 0 || local >= 1) continue;
                    double radius = 0.3 + local * 4 * s;
                    ring(pos, radius, radius + 0.25 * s, alpha(color, (1 - local) * 0.7f));
                }
            }
            case "Lichtsäule" -> {
                for (int i = 1; i <= 3; i++) {
                    double half = 0.15 * i * s * (0.4 + fade * 0.6);
                    Gizmos.cuboid(new AABB(pos.add(-half, 0, -half), pos.add(half, 14, half)),
                            GizmoStyle.fill(alpha(i == 1 ? 0xFFFFFF : color, fade * (0.8f - i * 0.2f))));
                }
            }
            case "Krater" -> {
                float open = Math.min(1f, t * 8), a = Math.min(1f, fade * 2);
                ring(pos, 1.6 * s * open, 1.85 * s * open, alpha(color, a * 0.6f));
                for (int i = 0; i < 9; i++) {
                    double angle = i * Math.PI * 2 / 9 + random.nextDouble() * 0.4;
                    Vec3 from = pos.add(0, 0.06, 0);
                    for (int step = 1; step <= 4; step++) {
                        Vec3 to = around(pos, step * 0.8 * s * open, angle + (random.nextDouble() - 0.5) * 0.35, 0.06);
                        Gizmos.line(from, to, alpha(0x101010, a), 9f - step);
                        Gizmos.line(from, to, alpha(color, a * 0.6f), Math.max(1f, 4f - step));
                        from = to;
                    }
                }
            }
            case "Funkenregen" -> {
                for (int i = 0; i < 40; i++) {
                    double angle = random.nextDouble() * Math.PI * 2, out = 1 + random.nextDouble() * 3 * s;
                    double up = 2 + random.nextDouble() * 4;
                    Gizmos.point(around(pos, out * t, angle, 1 + up * t - 5 * t * t), alpha(color, fade), 8f);
                }
            }
            default -> { }
        }
    }
}
