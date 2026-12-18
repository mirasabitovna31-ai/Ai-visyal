package dev.aivisyals.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import java.lang.reflect.Method;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;

public final class FeatureEffects {
    private static final int CYAN = 0xFF35F2FF, PINK = 0xFFFF3CA6, WHITE = 0xFFEAFBFF, PANEL = 0xA0101624;
    private static final long START_NANOS = System.nanoTime();
    private static final String[] BOOST_METHODS = {"getViewDistance","getViewDistance","getViewDistance","getSimulationDistance","getParticles","getCloudRenderMode","getEntityShadows","getBobView","getGraphicsMode","getBiomeBlendRadius","getMipmapLevels","getAo","getEntityDistanceScaling","getParticles","getRainParticles","getFov","getFov","getMaxFps","getMaxFps","getMaxFps","getAutoJump","getVsync","getFullscreen","getGraphicsMode","getViewDistance","getViewDistance","getMaxFps","getMaxFps","getViewDistance","getViewDistance"};
    private static final Object[] BOOST_VALUES = {8,6,4,4,"MINIMAL","OFF",false,false,"FAST",0,0,false,0.75,"MINIMAL",false,90,100,120,90,60,false,false,true,"FAST",4,6,120,120,4,6};
    private static final Map<String, Object> ORIGINAL_OPTIONS = new LinkedHashMap<>();
    private static boolean snapshotTaken = false;
    private FeatureEffects() {}

    public static void applyBoosts(MinecraftClient client) {
        if (client == null || client.options == null) return;
        boolean any = FeatureManager.of(Feature.Category.BOOST).stream()
            .anyMatch(f -> FeatureManager.enabled(f.id()) && f.metric() != 26 && f.metric() != 27);
        if (any && !snapshotTaken) {
            for (String getter : BOOST_METHODS) captureOption(client.options, getter);
            snapshotTaken = true;
        }
        if (!any && snapshotTaken) {
            restoreSnapshot(client.options);
            snapshotTaken = false;
            ORIGINAL_OPTIONS.clear();
        }
        if (FeatureManager.enabled("boost_26")) restoreDefaults(client.options);
        for (Feature f : FeatureManager.of(Feature.Category.BOOST)) {
            if (!FeatureManager.enabled(f.id())) continue;
            int i = f.metric();
            if (i == 25 || i == 26 || i == 27) continue;
            setOption(client.options, BOOST_METHODS[i], BOOST_VALUES[i]);
        }
        if (any || FeatureManager.enabled("boost_26")) {
            try { client.options.write(); } catch (RuntimeException ignored) { }
        }
    }

    private static void captureOption(GameOptions options, String getter) {
        if (ORIGINAL_OPTIONS.containsKey(getter)) return;
        try {
            Object option = options.getClass().getMethod(getter).invoke(options);
            if (option == null) return;
            for (Method m : option.getClass().getMethods()) {
                if (m.getName().equals("getValue") && m.getParameterCount() == 0) {
                    ORIGINAL_OPTIONS.put(getter, m.invoke(option));
                    return;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void restoreSnapshot(GameOptions options) {
        ORIGINAL_OPTIONS.forEach((getter, value) -> setOption(options, getter, value));
        try { options.write(); } catch (RuntimeException ignored) { }
    }
    private static void restoreDefaults(GameOptions o) {
        setOption(o,"getViewDistance",12); setOption(o,"getSimulationDistance",8);
        setOption(o,"getParticles","ALL"); setOption(o,"getCloudRenderMode","FANCY");
        setOption(o,"getEntityShadows",true); setOption(o,"getBobView",true);
        setOption(o,"getGraphicsMode","FANCY"); setOption(o,"getBiomeBlendRadius",2);
        setOption(o,"getMipmapLevels",4); setOption(o,"getEntityDistanceScaling",1.0);
        setOption(o,"getMaxFps",120); setOption(o,"getAutoJump",false); setOption(o,"getVsync",true);
    }
    private static void setOption(GameOptions options, String getter, Object requested) {
        try {
            Method get = options.getClass().getMethod(getter);
            Object instance = get.invoke(options);
            if (instance == null) return;
            Method set = null, read = null;
            for (Method m : instance.getClass().getMethods()) {
                if (m.getName().equals("setValue") && m.getParameterCount() == 1) set = m;
                if (m.getName().equals("getValue") && m.getParameterCount() == 0) read = m;
            }
            if (set == null || read == null) return;
            Object current = read.invoke(instance); Object value = requested;
            if (current instanceof Enum<?> old && requested instanceof String s) {
                Object found = null; for (Object e : old.getDeclaringClass().getEnumConstants()) if (((Enum<?>)e).name().equalsIgnoreCase(s)) { found = e; break; }
                if (found == null) return; value = found;
            } else if (current instanceof Integer && requested instanceof Number n) value = n.intValue();
            else if (current instanceof Double && requested instanceof Number n) value = n.doubleValue();
            else if (current instanceof Float && requested instanceof Number n) value = n.floatValue();
            else if (current instanceof Boolean && requested instanceof Boolean) value = requested;
            if (value != null && current.getClass().isInstance(value)) set.invoke(instance, value);
        } catch (ReflectiveOperationException | IllegalArgumentException ignored) { }
    }

    public static void render(DrawContext ctx, MinecraftClient mc) {
        if (mc == null || mc.player == null || mc.world == null) return;
        boolean minimal = FeatureManager.enabled("visual_24");
        boolean compact = FeatureManager.enabled("visual_25");
        boolean cyber = FeatureManager.enabled("visual_26");
        boolean background = FeatureManager.enabled("visual_27");
        int x = 8, y = 8, line = compact ? 9 : 11, shown = 0;
        for (Feature f : FeatureManager.all()) {
            if (!FeatureManager.enabled(f.id())) continue;
            if (f.category() == Feature.Category.VISUAL) {
                int m = f.metric();
                if (m >= 21) continue; // overlays below are drawn separately
                if (minimal && m != 0 && m != 1 && m != 5 && m != 6) continue;
            }
            String value = valueFor(f, mc);
            if (value == null || value.isBlank()) continue;
            int color = !cyber ? WHITE : f.category() == Feature.Category.PVP ? PINK : f.category() == Feature.Category.VISUAL ? CYAN : WHITE;
            if (shown == 0 && background) ctx.fill(x - 4, y - 4, x + 210, y + 14, PANEL);
            ctx.drawText(mc.textRenderer, "[" + f.category().name() + "] " + f.name() + ": " + value, x, y, color, true);
            y += line; shown++;
            if (y > mc.getWindow().getScaledHeight() - 12) { y = 8; x += 218; }
        }
        int cx = mc.getWindow().getScaledWidth()/2, cy = mc.getWindow().getScaledHeight()/2;
        if (FeatureManager.enabled("visual_22")) {
            ctx.fill(cx-5,cy,cx+6,cy+1,CYAN); ctx.fill(cx,cy-5,cx+1,cy+6,CYAN);
        }
        if (FeatureManager.enabled("visual_23")) {
            ctx.fill(cx-3,cy-3,cx+4,cy-2,PINK); ctx.fill(cx-3,cy+2,cx+4,cy+3,PINK);
            ctx.fill(cx-3,cy-2,cx-2,cy+2,PINK); ctx.fill(cx+3,cy-2,cx+4,cy+2,PINK);
        }
        if (FeatureManager.enabled("visual_28")) {
            int my = 8;
            for (Feature f : FeatureManager.all()) if (FeatureManager.enabled(f.id())) {
                ctx.drawText(mc.textRenderer, f.name(), mc.getWindow().getScaledWidth()-110, my, PINK, true);
                my += 10; if (my > mc.getWindow().getScaledHeight()-12) break;
            }
        }
        if (FeatureManager.enabled("visual_29")) {
            long seconds = (System.nanoTime()-START_NANOS)/1_000_000_000L;
            ctx.drawText(mc.textRenderer,"SESSION "+(seconds/60)+":"+String.format(Locale.ROOT,"%02d",seconds%60),8,mc.getWindow().getScaledHeight()-14,CYAN,true);
        }
        if (FeatureManager.enabled("visual_30")) ctx.drawText(mc.textRenderer,"AI-VISYALS // 1.21.4",mc.getWindow().getScaledWidth()-120,8,CYAN,true);
    }
    private static int countEntities(MinecraftClient mc) { int n = 0; for (Entity ignored : mc.world.getEntities()) n++; return n; }

    private static String valueFor(Feature f, MinecraftClient mc) {
        PlayerEntity p = mc.player; int i = f.metric();
        if (f.category() == Feature.Category.PVP) {
            Entity target = mc.crosshairTarget instanceof EntityHitResult hit ? hit.getEntity() : null;
            return switch (i) {
                case 0 -> target == null ? "none" : target.getName().getString();
                case 1 -> target instanceof LivingEntity l ? String.format(Locale.ROOT,"%.1f/%.1f",l.getHealth(),l.getMaxHealth()) : "n/a";
                case 2 -> target == null ? "n/a" : String.format(Locale.ROOT,"%.1fm",p.distanceTo(target));
                case 3 -> target == null ? "none" : target.getType().toString();
                case 4 -> target instanceof LivingEntity l ? Integer.toString(l.getArmor()) : "n/a";
                case 5 -> String.format(Locale.ROOT,"%.1f",p.getHealth());
                case 6 -> String.format(Locale.ROOT,"%.1f",p.getAbsorptionAmount());
                case 7 -> Integer.toString(p.getArmor());
                case 8 -> p.getMainHandStack().isEmpty() ? "empty" : p.getMainHandStack().getName().getString();
                case 9 -> String.format(Locale.ROOT,"%.0f%%",p.getAttackCooldownProgress(0)*100);
                case 10 -> target == null ? "no target" : "target acquired";
                case 11 -> p.getBlockPos().toShortString();
                case 12 -> String.format(Locale.ROOT,"%.1f %.1f %.1f",p.getX(),p.getY(),p.getZ());
                case 13 -> p.getHorizontalFacing().asString();
                case 14 -> String.format(Locale.ROOT,"%.1f / %.1f",p.getYaw(),p.getPitch());
                case 15 -> String.format(Locale.ROOT,"%.2f",p.getVelocity().length());
                case 16 -> String.format(Locale.ROOT,"%.2f",Math.sqrt(p.getVelocity().x*p.getVelocity().x+p.getVelocity().z*p.getVelocity().z));
                case 17 -> String.format(Locale.ROOT,"%.2f",p.getVelocity().y);
                case 18 -> Boolean.toString(p.isOnGround());
                case 19 -> Boolean.toString(!p.isOnGround());
                case 20 -> Boolean.toString(p.isSprinting());
                case 21 -> Boolean.toString(p.isSneaking());
                case 22 -> Integer.toString(p.getHungerManager().getFoodLevel());
                case 23 -> String.format(Locale.ROOT,"%.1f",p.getHungerManager().getSaturationLevel());
                case 24 -> Integer.toString(p.getStatusEffects().size());
                case 25 -> p.getStatusEffects().stream().findFirst().map(e -> e.getEffectType().value().getName().getString()+" "+e.getDuration()).orElse("none");
                case 26 -> Integer.toString(countEntities(mc));
                case 27 -> Long.toString(mc.world.getPlayers().size());
                case 28,29 -> target == null ? "idle" : "tracking target";
                default -> "active";
            };
        }
        if (f.category() == Feature.Category.VISUAL) {
            return switch (i) {
                case 0,13 -> p.getBlockPos().toShortString();
                case 1 -> Integer.toString(mc.getCurrentFps());
                case 2 -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                case 3 -> mc.world.getBiome(p.getBlockPos()).getKey().map(k -> k.getValue().toString()).orElse("unknown");
                case 4 -> p.getHorizontalFacing().asString();
                case 5 -> "HUD ACTIVE";
                case 23 -> "minimal layout"; case 24 -> "compact layout"; case 25 -> "cyber palette"; case 26 -> "panel enabled"; case 27 -> "active modules: "+FeatureManager.enabledCount(); case 29 -> "AI-Visyals";
                case 6 -> String.format(Locale.ROOT,"%.0f/%.0f",p.getHealth(),p.getMaxHealth());
                case 7 -> Integer.toString(p.getArmor());
                case 8 -> Integer.toString(p.getHungerManager().getFoodLevel());
                case 9 -> p.getStatusEffects().stream().map(e -> e.getEffectType().value().getName().getString()).limit(3).reduce((a,b)->a+", "+b).orElse("none");
                case 10 -> p.getStatusEffects().stream().findFirst().map(e -> Integer.toString(e.getDuration()/20)+"s").orElse("none");
                case 11,12 -> String.format(Locale.ROOT,"%.2f",p.getVelocity().length());
                case 14 -> (p.getBlockX() >> 4)+", "+(p.getBlockZ() >> 4);
                case 15 -> Integer.toString(mc.world.getLightLevel(LightType.BLOCK,p.getBlockPos()));
                case 16 -> Integer.toString(mc.world.getLightLevel(LightType.SKY,p.getBlockPos()));
                case 17 -> mc.world.isRaining() ? "rain" : "clear";
                case 18 -> Long.toString(mc.world.getTimeOfDay());
                case 19 -> mc.world.getRegistryKey().getValue().toString();
                case 20 -> Long.toString(mc.world.getTime()/24000L);
                case 21,22 -> "+";
                default -> "ACTIVE";
            };
        }
        return switch (i) {
            case 25 -> "vanilla graphics profile restored";
            case 26 -> "FPS " + mc.getCurrentFps() + " | active " + FeatureManager.enabledCount();
            case 27 -> "client settings profile active";
            case 28 -> "low render distance profile";
            case 29 -> "balanced render distance profile";
            default -> "enabled";
        };
    }
}
