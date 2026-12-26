package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.network.GantryDeployPayload;
import com.pachecows.ironcraft.network.HallOfArmorListPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class StarkGantryScreen extends Screen {
    private static final int PAGE_SIZE = 6;
    private final HallOfArmorListPayload data;
    private int page = 0;
    private final Set<BlockPos> selectedForHpp = new HashSet<>();
    private final List<HoloActionBtn> dynamicButtons = new ArrayList<>();

    public StarkGantryScreen(HallOfArmorListPayload data) {
        super(Text.literal("Stark Hall of Armor — Suit Deployment"));
        this.data = data;
        // Pre-select all occupied stands so user can uncheck any they want to leave behind!
        for (var s : data.stands()) {
            if (s.occupied()) selectedForHpp.add(s.pos());
        }
    }

    @Override
    protected void init() {
        super.init();
        rebuildWidgets();
    }

    private void rebuildWidgets() {
        for (HoloActionBtn b : dynamicButtons) this.remove(b);
        dynamicButtons.clear();

        int panelW = 360, panelH = 228;
        int l = (this.width - panelW) / 2;
        int t = (this.height - panelH) / 2;

        List<HallOfArmorListPayload.StandEntry> stands = data.stands();
        int start = page * PAGE_SIZE;
        int end = Math.min(stands.size(), start + PAGE_SIZE);

        for (int i = start; i < end; i++) {
            HallOfArmorListPayload.StandEntry s = stands.get(i);
            int row = i - start;
            int ry = t + 36 + row * 27;

            if (s.occupied()) {
                boolean isSel = selectedForHpp.contains(s.pos());
                addBtn(l + panelW - 164, ry + 3, 28, 17, isSel ? "[X]" : "[ ]", isSel ? 0x22D3EE : 0x64748B, () -> {
                    if (selectedForHpp.contains(s.pos())) selectedForHpp.remove(s.pos());
                    else selectedForHpp.add(s.pos());
                    rebuildWidgets();
                });

                if (!data.playerWearingSuit()) {
                    addBtn(l + panelW - 132, ry + 3, 54, 17, "DEPLOY", 0x38BDF8, () -> {
                        ClientPlayNetworking.send(new GantryDeployPayload(data.gantryPos(), s.pos(), GantryDeployPayload.MODE_DEPLOY, List.of()));
                        this.close();
                    });
                }
                addBtn(l + panelW - 74, ry + 3, 62, 17, "SENTRY", 0xF59E0B, () -> {
                    ClientPlayNetworking.send(new GantryDeployPayload(data.gantryPos(), s.pos(), GantryDeployPayload.MODE_SENTRY, List.of()));
                    this.close();
                });
            } else if (data.playerWearingSuit()) {
                addBtn(l + panelW - 76, ry + 3, 66, 17, "DOCK SUIT", 0x10B981, () -> {
                    ClientPlayNetworking.send(new GantryDeployPayload(data.gantryPos(), s.pos(), GantryDeployPayload.MODE_DOCK, List.of()));
                    this.close();
                });
            }
        }

        int totalPages = Math.max(1, (stands.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (totalPages > 1) {
            if (page > 0) addBtn(l + 10, t + panelH - 22, 42, 16, "<", 0x38BDF8, () -> { page--; rebuildWidgets(); });
            if (page < totalPages - 1) addBtn(l + 54, t + panelH - 22, 42, 16, ">", 0x38BDF8, () -> { page++; rebuildWidgets(); });
        }

        // Launch ONLY Selected Suits for House Party Protocol!
        addBtn(l + 102, t + panelH - 22, 122, 16, "HOUSE PARTY (" + selectedForHpp.size() + ")", 0xEF4444, () -> {
            ClientPlayNetworking.send(new GantryDeployPayload(data.gantryPos(), data.gantryPos(),
                GantryDeployPayload.MODE_HOUSE_PARTY, List.copyOf(selectedForHpp)));
            this.close();
        });
        addBtn(l + 228, t + panelH - 22, 72, 16, "RECALL ALL", 0x10B981, () -> {
            ClientPlayNetworking.send(new GantryDeployPayload(data.gantryPos(), data.gantryPos(),
                GantryDeployPayload.MODE_RECALL_SENTRIES, List.of()));
            this.close();
        });
        addBtn(l + 304, t + panelH - 22, 46, 16, "CLOSE", 0x94A3B8, this::close);
    }

    private void addBtn(int x, int y, int w, int h, String label, int accent, Runnable action) {
        HoloActionBtn btn = new HoloActionBtn(x, y, w, h, label, accent, b -> action.run());
        this.addDrawableChild(btn);
        dynamicButtons.add(btn);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int panelW = 360, panelH = 228;
        int l = (this.width - panelW) / 2;
        int t = (this.height - panelH) / 2;

        ctx.fill(l - 2, t - 2, l + panelW + 2, t + panelH + 2, 0x2638BDF8);
        ctx.fill(l, t, l + panelW, t + panelH, 0x7A041528);
        int sweepY = t + 4 + (int) ((System.currentTimeMillis() / 16L) % Math.max(1, panelH - 8));
        ctx.fill(l + 1, sweepY, l + panelW - 1, sweepY + 3, 0x2838BDF8);
        for (int sy = t + 4; sy < t + panelH; sy += 4) {
            ctx.fill(l + 1, sy, l + panelW - 1, sy + 1, 0x1038BDF8);
        }
        drawBorder(ctx, l, t, panelW, panelH, 0xAA38BDF8);
        ctx.fill(l, t, l + 24, t + 2, 0xFF38BDF8);
        ctx.fill(l + panelW - 24, t, l + panelW, t + 2, 0xFF38BDF8);
        ctx.fill(l + 1, t + 25, l + panelW - 1, t + 26, 0x5538BDF8);

        int range = JarvisHudOverlay.isVeronicaOnline() ? 256 : 128;
        ctx.drawTextWithShadow(this.textRenderer,
            "J.A.R.V.I.S. // HALL OF ARMOR  (" + range + "m LINK: " + data.stands().size() + " STANDS)",
            l + 10, t + 9, 0xFF7DD3FC);

        List<HallOfArmorListPayload.StandEntry> stands = data.stands();
        if (stands.isEmpty()) {
            ctx.drawTextWithShadow(this.textRenderer, "No Stark Armor Stands detected within " + range + " blocks.", l + 46, t + 92, 0xFF94A3B8);
            ctx.drawTextWithShadow(this.textRenderer, "Place Stark Armor Stands anywhere within " + range + "m to link!", l + 36, t + 108, 0xFF64748B);
        } else {
            int start = page * PAGE_SIZE;
            int end = Math.min(stands.size(), start + PAGE_SIZE);
            for (int i = start; i < end; i++) {
                HallOfArmorListPayload.StandEntry s = stands.get(i);
                int row = i - start;
                int ry = t + 36 + row * 27;

                ctx.fill(l + 10, ry, l + panelW - 10, ry + 23, s.occupied() ? 0x9908172B : 0x7706101E);
                drawBorder(ctx, l + 10, ry, panelW - 20, 23, s.occupied() ? 0x6638BDF8 : 0x33475569);

                ctx.fill(l + 13, ry + 3, l + 17, ry + 20, 0xFF000000 | s.primaryRgb());
                ctx.fill(l + 18, ry + 3, l + 21, ry + 20, 0xFF000000 | s.secondaryRgb());
                ctx.fill(l + 22, ry + 3, l + 24, ry + 20, 0xFF000000 | s.glowRgb());

                ctx.drawTextWithShadow(this.textRenderer, s.suitName() + " [" + s.distanceMeters() + "m]",
                    l + 29, ry + 3, s.occupied() ? 0xFFF8FAFC : 0xFF94A3B8);
                ctx.drawTextWithShadow(this.textRenderer, s.details(), l + 29, ry + 13, 0xFF7DD3FC);
            }
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    private static class HoloActionBtn extends ButtonWidget {
        private final String labelText;
        private final int accentRgb;

        public HoloActionBtn(int x, int y, int w, int h, String label, int accentRgb, PressAction onPress) {
            super(x, y, w, h, net.minecraft.text.Text.literal(label), onPress, DEFAULT_NARRATION_SUPPLIER);
            this.labelText = label;
            this.accentRgb = accentRgb;
        }

        @Override
        protected void drawIcon(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean hovered = this.isHovered();
            int x = this.getX(), y = this.getY(), w = this.getWidth(), h = this.getHeight();
            ctx.fill(x, y, x + w, y + h, hovered ? 0xDD0F2E4A : 0xAA081A2E);
            drawBorder(ctx, x, y, w, h, hovered ? (0xFF000000 | accentRgb) : (0x99000000 | accentRgb));
            var tr = MinecraftClient.getInstance().textRenderer;
            ctx.drawTextWithShadow(tr, labelText, x + (w - tr.getWidth(labelText)) / 2, y + (h - 8) / 2 + 1, 0xFFFFFFFF);
        }
    }
}
