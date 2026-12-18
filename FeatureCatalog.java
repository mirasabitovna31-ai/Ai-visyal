package dev.aivisyals.client;

/** The complete 90-entry client-side feature registry. */
public final class FeatureCatalog {
    private FeatureCatalog() {}
    private static final String[][] NAMES = {
      {"Target name","Target health","Target distance","Target type","Target armor","Player health","Absorption","Player armor","Held item","Attack cooldown","Target lock status","Target block position","Player coordinates","Facing direction","Yaw / pitch","Movement speed","Horizontal speed","Vertical speed","On-ground state","Airborne state","Sprint state","Sneak state","Food level","Saturation","Active effects count","First effect timer","Loaded entity count","Loaded player count","Combat state","Combat summary"},
      {"Coordinates HUD","FPS counter","Local clock","Biome name","Facing HUD","Status panel","Health readout","Armor readout","Food readout","Effect list","Effect timers","Velocity readout","Speed readout","XYZ coordinates","Chunk coordinates","Block light level","Sky light level","Weather state","World time","Dimension name","World day","Crosshair dot","Crosshair frame","Minimal HUD layout","Compact HUD layout","Cyberpunk palette","HUD panel background","Enabled module list","Session timer","Version watermark"},
      {"Render distance 8","Render distance 6","Render distance 4","Simulation distance 4","Minimal particles","Clouds off","Entity shadows off","View bobbing off","Fast graphics","Biome blend 0","Mipmaps 0","Ambient occlusion off","Entity distance 75%","Particles minimal","Rain particles off","FOV 90","FOV 100","FPS limit 120","FPS limit 90","FPS limit 60","Auto-jump off","VSync off","Fullscreen option on","Low-detail profile","Memory-safe profile","Restore vanilla defaults","Performance monitor","Optimization status","Low-render profile","Balanced-render profile"}
    };

    public static void registerAll() {
        for (int group = 0; group < 3; group++) {
            Feature.Category cat = Feature.Category.values()[group];
            for (int i = 0; i < 30; i++) {
                String name = NAMES[group][i];
                FeatureManager.register(new Feature(cat.name().toLowerCase() + "_" + (i + 1), name,
                    descriptionFor(cat, i, name), cat, i));
            }
        }
    }

    private static String descriptionFor(Feature.Category c, int index, String name) {
        return switch (c) {
            case PVP -> "Live client-side combat information: " + name + ". No automated aiming, attacks or movement.";
            case VISUAL -> "Displays or changes the client HUD: " + name + ".";
            case BOOST -> index == 25 ? "Restore Minecraft's standard graphics options." :
                index == 26 ? "Show live FPS and active optimization count." :
                index == 27 ? "Show which client performance settings are active." :
                "Applies the corresponding Minecraft client graphics option/profile: " + name + ".";
        };
    }
}
