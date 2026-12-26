package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.block.StarkFabricationRecipes;
import com.pachecows.ironcraft.network.FabricatePayload;
import com.pachecows.ironcraft.screen.StarkFabricationScreenHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class StarkFabricationScreen extends HandledScreen<StarkFabricationScreenHandler> {
    private static final int PAGE_SIZE = 6;
    private int activeCategory = StarkFabricationRecipes.CAT_REACTORS;
    private int page = 0;
    private int selectedIndex = 0;
    private final List<HoloButton> buttons = new ArrayList<>();

    public StarkFabricationScreen(StarkFabricationScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 356;
        this.backgroundHeight = 224;
    }

    @Override
    protected void init() {
        super.init();
        rebuildWidgets();
    }

    private void rebuildWidgets() {
        for (HoloButton b : buttons) this.remove(b);
        buttons.clear();

        int l = this.x, t = this.y;
        // 6 Clean Category Tabs (covers EVERY IronCraft item!)
        String[] names = {"CORES", "MODS", "WEAPONS", "TECH", "ALLOYS", "SUIT"};
        int[] colors = {0x38BDF8, 0xF59E0B, 0xEF4444, 0x10B981, 0xA855F7, 0x22D3EE};
        for (int c = 0; c < 6; c++) {
            int cat = c;
            addBtn(l + 8 + c * 57, t + 25, 55, 14, names[c], colors[c],
                () -> activeCategory == cat,
                () -> { activeCategory = cat; page = 0; selectedIndex = 0; rebuildWidgets(); });
        }

        List<StarkFabricationRecipes.Recipe> list = StarkFabricationRecipes.byCategory(activeCategory);
        int start = page * PAGE_SIZE;
        int end = Math.min(list.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            int idx = i;
            int row = i - start;
            StarkFabricationRecipes.Recipe r = list.get(i);
            addBtn(l + 10, t + 46 + row * 23, 158, 20, "    " + r.name(), 0x38BDF8,
                () -> selectedIndex == idx, () -> selectedIndex = idx);
        }

        // Pagination buttons for categories with >6 items (Weapons=12, Tech=14, etc.)
        int totalPages = Math.max(1, (list.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (totalPages > 1) {
            if (page > 0) addBtn(l + 10, t + 190, 52, 16, "< PREV", 0x38BDF8, () -> false, () -> { page--; selectedIndex = page * PAGE_SIZE; rebuildWidgets(); });
            if (page < totalPages - 1) addBtn(l + 116, t + 190, 52, 16, "NEXT >", 0x38BDF8, () -> false, () -> { page++; selectedIndex = page * PAGE_SIZE; rebuildWidgets(); });
        }

        // Fabricate Action Button
        addBtn(l + 180, t + 190, 166, 20, "FABRICATE BLUEPRINT", 0x22D3EE,
            () -> {
                if (client == null || client.player == null || selectedIndex >= list.size()) return false;
                return StarkFabricationRecipes.canCraft(client.player, list.get(selectedIndex));
            },
            () -> {
                if (selectedIndex < list.size()) {
                    ClientPlayNetworking.send(new FabricatePayload(list.get(selectedIndex).id()));
                }
            });
    }

    private void addBtn(int x, int y, int w, int h, String label, int accent, BooleanSupplier active, Runnable onClick) {
        HoloButton b = new HoloButton(x, y, w, h, label, accent, active, btn -> onClick.run());
        this.addDrawableChild(b);
        buttons.add(b);
    }

    @Override
    protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
        int l = this.x, t = this.y;

        int pxShift = (int) Math.max(-5, Math.min(5, (mouseX - (l + backgroundWidth / 2)) * 0.02));
        int pyShift = (int) Math.max(-4, Math.min(4, (mouseY - (t + backgroundHeight / 2)) * 0.02));
        ctx.fill(l - 4, t - 4, l + backgroundWidth + 4, t + backgroundHeight + 4, 0x1638BDF8);
        ctx.fill(l - 2, t - 2, l + backgroundWidth + 2, t + backgroundHeight + 2, 0x2A38BDF8);
        ctx.fill(l, t, l + backgroundWidth, t + backgroundHeight, 0x82031224);
        for (int gx = l + 16 + pxShift; gx < l + backgroundWidth - 4; gx += 24) {
            ctx.fill(gx, t + 22, gx + 1, t + backgroundHeight - 2, 0x0C38BDF8);
        }
        int sweepY = t + 4 + (int) ((System.currentTimeMillis() / 16L) % Math.max(1, backgroundHeight - 8));
        ctx.fill(l + 1, sweepY, l + backgroundWidth - 1, sweepY + 3, 0x2838BDF8);
        for (int sy = t + 4; sy < t + backgroundHeight; sy += 4) {
            ctx.fill(l + 1, sy, l + backgroundWidth - 1, sy + 1, 0x0E38BDF8);
        }
        drawHoloRing(ctx, l + 263 + pxShift, t + 102 + pyShift, 48, 0x3338BDF8);
        drawHoloRing(ctx, l + 263 + pxShift, t + 102 + pyShift, 32, 0x4422D3EE);

        drawBorder(ctx, l, t, backgroundWidth, backgroundHeight, 0x9938BDF8);
        ctx.fill(l, t, l + 22, t + 2, 0xFF38BDF8);
        ctx.fill(l + backgroundWidth - 22, t, l + backgroundWidth, t + 2, 0xFF38BDF8);
        ctx.fill(l, t + backgroundHeight - 2, l + 22, t + backgroundHeight, 0xFF38BDF8);
        ctx.fill(l + backgroundWidth - 22, t + backgroundHeight - 2, l + backgroundWidth, t + backgroundHeight, 0xFF38BDF8);
        ctx.fill(l + 1, t + 21, l + backgroundWidth - 1, t + 22, 0x5538BDF8);
        ctx.fill(l + 173, t + 44, l + 174, t + backgroundHeight - 10, 0x4438BDF8);

        List<StarkFabricationRecipes.Recipe> list = StarkFabricationRecipes.byCategory(activeCategory);
        int start = page * PAGE_SIZE;
        int end = Math.min(list.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            int row = i - start;
            ctx.drawItem(new ItemStack(list.get(i).output()), l + 12, t + 48 + row * 23);
        }

        int totalPages = Math.max(1, (list.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (totalPages > 1) {
            String pg = (page + 1) + "/" + totalPages;
            ctx.drawTextWithShadow(this.textRenderer, pg, l + 88 - this.textRenderer.getWidth(pg) / 2, t + 194, 0xFF7DD3FC);
        }

        if (selectedIndex < list.size()) {
            StarkFabricationRecipes.Recipe r = list.get(selectedIndex);
            int rx = l + 180;
            ctx.drawTextWithShadow(this.textRenderer, r.name().toUpperCase(), rx, t + 48, 0xFF7DD3FC);
            ctx.drawItem(new ItemStack(r.output(), r.outputCount()), rx + 74, t + 64);

            ctx.drawTextWithShadow(this.textRenderer, "REQUIRED MATERIALS:", rx, t + 92, 0xFF94A3B8);
            PlayerEntity player = this.client != null ? this.client.player : null;
            int iy = t + 106;
            for (StarkFabricationRecipes.Ingredient ing : r.ingredients()) {
                int have = player != null ? StarkFabricationRecipes.countItem(player, ing.item()) : 0;
                boolean enough = (player != null && player.getAbilities().creativeMode) || have >= ing.count();
                ctx.drawItem(new ItemStack(ing.item()), rx, iy - 3);
                String line = ing.item().getName().getString() + " (" + have + "/" + ing.count() + ")";
                ctx.drawTextWithShadow(this.textRenderer, line, rx + 20, iy + 1, enough ? 0xFF4ADE80 : 0xFFF87171);
                iy += 19;
            }
        }
    }

    private static void drawHoloRing(DrawContext ctx, int cx, int cy, int r, int color) {
        double rot = (System.currentTimeMillis() % 8000L) / 8000.0 * Math.PI * 2.0;
        for (int i = 0; i < 32; i++) {
            if (i % 8 == 0) continue;
            double a = rot + i * (Math.PI * 2.0 / 32.0);
            ctx.fill(cx + (int) Math.round(Math.cos(a) * r), cy + (int) Math.round(Math.sin(a) * r),
                cx + (int) Math.round(Math.cos(a) * r) + 2, cy + (int) Math.round(Math.sin(a) * r) + 2, color);
        }
    }

    @Override
    protected void drawForeground(DrawContext ctx, int mouseX, int mouseY) {
        ctx.drawTextWithShadow(this.textRenderer, "STARK INDUSTRIES // HOLOGRAPHIC FABRICATOR", 10, 7, 0xFF7DD3FC);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(ctx, mouseX, mouseY);
    }

    private static void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    private static class HoloButton extends ButtonWidget {
        private final String labelText;
        private final int accentRgb;
        private final BooleanSupplier activeSupplier;

        public HoloButton(int x, int y, int w, int h, String label, int accentRgb,
                          BooleanSupplier activeSupplier, PressAction onPress) {
            super(x, y, w, h, net.minecraft.text.Text.literal(label), onPress, DEFAULT_NARRATION_SUPPLIER);
            this.labelText = label;
            this.accentRgb = accentRgb;
            this.activeSupplier = activeSupplier;
        }

        @Override
        protected void drawIcon(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean active = activeSupplier.getAsBoolean();
            boolean hovered = this.isHovered();
            int x = this.getX(), y = this.getY(), w = this.getWidth(), h = this.getHeight();
            int bg = active ? 0xBB0A2E44 : (hovered ? 0xCC10253E : 0x99061222);
            int border = active ? (0xFF000000 | accentRgb) : (hovered ? 0xCC7DD3FC : 0x5538BDF8);
            ctx.fill(x, y, x + w, y + h, bg);
            drawBorder(ctx, x, y, w, h, border);
            if (active) ctx.fill(x + 1, y + 1, x + 3, y + h - 1, 0xFF000000 | accentRgb);

            var tr = MinecraftClient.getInstance().textRenderer;
            int tx = labelText.startsWith("    ") ? x + 6 : x + (w - tr.getWidth(labelText)) / 2;
            ctx.drawTextWithShadow(tr, labelText, tx, y + (h - 8) / 2 + 1, active ? 0xFFFFFFFF : 0xFFCBD5E1);
        }
    }
}
