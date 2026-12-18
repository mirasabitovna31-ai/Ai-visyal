package dev.aivisyals.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class VisyalsScreen extends Screen {
    private static final int CYAN = 0xFF35F2FF;
    private static final int PINK = 0xFFFF3CA6;
    private static final int MUTED = 0xFF91A8BC;
    private Feature.Category category = Feature.Category.PVP;
    private int page = 0;

    public VisyalsScreen() { super(Text.literal("AI-Visyals")); }
    private VisyalsScreen(Feature.Category category, int page) {
        this(); this.category = category; this.page = Math.max(0, Math.min(2, page));
    }

    @Override protected void init() {
        int c = width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("PVP"), b -> open(Feature.Category.PVP, 0))
            .dimensions(c - 150, 48, 94, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("VISUAL"), b -> open(Feature.Category.VISUAL, 0))
            .dimensions(c - 47, 48, 94, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("BOOST"), b -> open(Feature.Category.BOOST, 0))
            .dimensions(c + 56, 48, 94, 22).build());

        var features = FeatureManager.of(category);
        int start = page * 10;
        int listWidth = Math.min(340, Math.max(220, width - 28));
        int left = c - listWidth / 2;
        for (int i = start; i < Math.min(start + 10, features.size()); i++) {
            Feature f = features.get(i);
            boolean enabled = FeatureManager.enabled(f.id());
            String state = enabled ? "[ON]  " : "[OFF] ";
            int row = i - start;
            addDrawableChild(ButtonWidget.builder(Text.literal(state + f.name()), b -> {
                FeatureManager.toggle(f.id()); open(category, page);
            }).dimensions(left, 82 + row * 22, listWidth, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("< PREV"), b -> open(category, Math.max(0, page - 1)))
            .dimensions(c - 150, 312, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("NEXT >"), b -> open(category, Math.min(2, page + 1)))
            .dimensions(c + 58, 312, 92, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), b -> close())
            .dimensions(c - 45, 339, 90, 20).build());
    }

    private void open(Feature.Category c, int p) {
        if (client != null) client.setScreen(new VisyalsScreen(c, p));
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(0, 0, width, height, 0xD9060A14);
        int panelW = Math.min(380, width - 16);
        int left = (width - panelW) / 2;
        ctx.fill(left, 10, left + panelW, height - 10, 0xEF101A2A);
        ctx.fill(left, 10, left + panelW, 13, CYAN);
        ctx.fill(left, height - 13, left + panelW, height - 10, PINK);
        ctx.drawCenteredTextWithShadow(textRenderer, "AI-VISYALS // CLIENT CONTROL", width / 2, 20, CYAN);
        ctx.drawCenteredTextWithShadow(textRenderer, "PVP  •  VISUAL  •  BOOST", width / 2, 34, MUTED);
        ctx.drawCenteredTextWithShadow(textRenderer,
            category.name() + "  |  PAGE " + (page + 1) + "/3  |  ACTIVE " + FeatureManager.enabledCount() + "/90",
            width / 2, 74, PINK);
        super.render(ctx, mouseX, mouseY, delta);
        Feature f = hoveredFeature(mouseX, mouseY);
        if (f != null) {
            ctx.fill(left + 8, height - 39, left + panelW - 8, height - 20, 0xD91B2940);
            ctx.drawCenteredTextWithShadow(textRenderer, f.description(), width / 2, height - 33, 0xFFEAFBFF);
        }
    }

    private Feature hoveredFeature(int mx, int my) {
        int row = (my - 82) / 22;
        if (row < 0 || row >= 10 || my > 302) return null;
        int index = page * 10 + row;
        var list = FeatureManager.of(category);
        return index < list.size() ? list.get(index) : null;
    }

    @Override public boolean shouldPause() { return false; }
}
