package com.pachecows.ironcraft.client;

import com.pachecows.ironcraft.network.StationActionPayload;
import com.pachecows.ironcraft.reactor.ReactorData;
import com.pachecows.ironcraft.reactor.ReactorMod;
import com.pachecows.ironcraft.screen.StarkArmorStationScreenHandler;
import com.pachecows.ironcraft.suit.SuitAbility;
import com.pachecows.ironcraft.suit.SuitAlloy;
import com.pachecows.ironcraft.suit.SuitData;
import com.pachecows.ironcraft.suit.SuitPreset;
import com.pachecows.ironcraft.suit.SuitScale;
import com.pachecows.ironcraft.suit.SuitWeapon;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class StarkArmorStationScreen extends HandledScreen<StarkArmorStationScreenHandler> {
    private static final int TAB_CORE = 0;
    private static final int TAB_DESIGN = 1;
    private static final int TAB_WEAPONS = 2;
    private static final int TAB_TECH = 3;
    private static final int TAB_HALL = 4;

    private int activeTab = TAB_DESIGN;
    private int colorChannel = 0; // 0 = Primary, 1 = Secondary, 2 = Glow
    private int weaponsPage = 0;
    private int techPage = 0;
    private int hallPage = 0;
    private final List<StarkButton> dynamicButtons = new ArrayList<>();

    public StarkArmorStationScreen(StarkArmorStationScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 340;
        this.backgroundHeight = 240;
        this.playerInventoryTitleX = 89;
        this.playerInventoryTitleY = 141;
    }

    @Override
    protected void init() {
        super.init();
        rebuildWidgets();
    }

    private void rebuildWidgets() {
        for (StarkButton b : dynamicButtons) this.remove(b);
        dynamicButtons.clear();

        int l = this.x, t = this.y;

        // 5 Movie-Style Holographic Nav Pills
        addStarkBtn(l + 68, t + 6, 48, 15, "CORE", 0x38BDF8, -1, () -> activeTab == TAB_CORE, () -> { activeTab = TAB_CORE; rebuildWidgets(); });
        addStarkBtn(l + 119, t + 6, 52, 15, "DESIGN", 0xE6B83A, -1, () -> activeTab == TAB_DESIGN, () -> { activeTab = TAB_DESIGN; rebuildWidgets(); });
        addStarkBtn(l + 174, t + 6, 54, 15, "WEAPONS", 0x38BDF8, -1, () -> activeTab == TAB_WEAPONS, () -> { activeTab = TAB_WEAPONS; rebuildWidgets(); });
        addStarkBtn(l + 231, t + 6, 44, 15, "TECH", 0x10B981, -1, () -> activeTab == TAB_TECH, () -> { activeTab = TAB_TECH; rebuildWidgets(); });
        addStarkBtn(l + 278, t + 6, 54, 15, "SUITS", 0xF59E0B, -1, () -> activeTab == TAB_HALL, () -> { activeTab = TAB_HALL; rebuildWidgets(); });

        int px = l + 142;

        if (activeTab == TAB_CORE) {
            addStarkBtn(px, t + 95, 190, 17, "INSTALL MOD CHIP  (MOD -> CORE)", 0xF59E0B, -1,
                () -> false, () -> sendAction(StationActionPayload.INSTALL_REACTOR_MOD, ""));
            addStarkBtn(px, t + 116, 93, 17, "IMPLANT -> PLAYER", 0x38BDF8, -1,
                () -> false, () -> sendAction(StationActionPayload.INSTALL_REACTOR_TO_SUIT, ""));
            addStarkBtn(px + 97, t + 116, 93, 17, "EXTRACT CORE", 0x94A3B8, -1,
                () -> false, () -> sendAction(StationActionPayload.EXTRACT_REACTOR_FROM_SUIT, ""));
        } else if (activeTab == TAB_DESIGN) {
            addStarkBtn(px, t + 28, 61, 14, "ALLOY", 0x38BDF8, -1,
                () -> false, () -> sendAction(StationActionPayload.CYCLE_ALLOY, ""));
            addStarkBtn(px + 64, t + 28, 61, 14, "FRAME", 0xA855F7, -1,
                () -> {
                    SuitData sd = this.handler.getPrimarySuitData();
                    return sd != null && sd.getScale() != SuitScale.STANDARD;
                },
                () -> sendAction(StationActionPayload.CYCLE_SCALE, ""));
            addStarkBtn(px + 128, t + 28, 62, 14, "BLK DMG", 0xEF4444, -1,
                () -> {
                    SuitData sd = this.handler.getPrimarySuitData();
                    return sd != null && sd.blockDestruction();
                },
                () -> sendAction(StationActionPayload.TOGGLE_BLOCK_DESTRUCTION, ""));

            // Custom RGB Channel Selector + 3D Cosmetics (FX / CORE / BACK)
            addStarkBtn(px, t + 64, 36, 13, "MAIN", 0x38BDF8, -1, () -> colorChannel == 0, () -> colorChannel = 0);
            addStarkBtn(px + 38, t + 64, 36, 13, "TRIM", 0xE6B83A, -1, () -> colorChannel == 1, () -> colorChannel = 1);
            addStarkBtn(px + 76, t + 64, 36, 13, "GLOW", 0x22D3EE, -1, () -> colorChannel == 2, () -> colorChannel = 2);
            addStarkBtn(px + 114, t + 64, 37, 13, "FX:" + SuitFinishManager.getFinishName(SuitFinishManager.getFinish()).substring(0, 2), 0xC084FC, -1,
                () -> SuitFinishManager.getFinish() != SuitFinishManager.NORMAL,
                () -> { SuitFinishManager.setFinish(SuitFinishManager.getFinish() + 1); rebuildWidgets(); });
            addStarkBtn(px + 153, t + 64, 37, 13, "C:" + SuitFinishManager.getCoreShapeShort(), 0x38BDF8, -1,
                () -> SuitFinishManager.getCoreShape() != SuitFinishManager.CORE_AUTO,
                () -> { SuitFinishManager.cycleCoreShape(); rebuildWidgets(); });
            addStarkBtn(px, t + 121, 190, 13, "3D BACK: " + SuitFinishManager.getBackDisplayName(), 0xF59E0B, -1,
                () -> SuitFinishManager.getBackAttachment() != SuitFinishManager.BACK_AERO,
                () -> { SuitFinishManager.cycleBackAttachment(); rebuildWidgets(); });
        } else if (activeTab == TAB_WEAPONS) {
            SuitWeapon[] weapons = SuitWeapon.values();
            int perPage = 12;
            int totalPages = Math.max(1, (weapons.length + perPage - 1) / perPage);
            weaponsPage = Math.max(0, Math.min(weaponsPage, totalPages - 1));
            int start = weaponsPage * perPage;
            int end = Math.min(weapons.length, start + perPage);
            for (int i = start; i < end; i++) {
                SuitWeapon w = weapons[i];
                int idx = i - start;
                int col = idx % 2, row = idx / 2;
                addStarkBtn(px + col * 97, t + 28 + row * 15, 93, 13, shortWeaponName(w) + " [T" + w.getMinReactorTier() + "]", 0x38BDF8, -1,
                    () -> { SuitData sd = this.handler.getPrimarySuitData(); return sd != null && sd.hasWeapon(w); },
                    () -> sendAction(StationActionPayload.TOGGLE_WEAPON, w.getId()));
            }
            if (totalPages > 1) {
                addStarkBtn(px, t + 121, 56, 13, "< PREV", 0x38BDF8, -1, () -> false, () -> { weaponsPage = (weaponsPage + totalPages - 1) % totalPages; rebuildWidgets(); });
                addStarkBtn(px + 60, t + 121, 70, 13, "PAGE " + (weaponsPage + 1) + "/" + totalPages, 0x94A3B8, -1, () -> true, () -> {});
                addStarkBtn(px + 134, t + 121, 56, 13, "NEXT >", 0x38BDF8, -1, () -> false, () -> { weaponsPage = (weaponsPage + 1) % totalPages; rebuildWidgets(); });
            }
        } else if (activeTab == TAB_TECH) {
            SuitAbility[] abilities = SuitAbility.values();
            int perPage = 18;
            int totalPages = Math.max(1, (abilities.length + perPage - 1) / perPage);
            techPage = Math.max(0, Math.min(techPage, totalPages - 1));
            int start = techPage * perPage;
            int end = Math.min(abilities.length, start + perPage);
            for (int i = start; i < end; i++) {
                SuitAbility a = abilities[i];
                int idx = i - start;
                int col = idx % 3, row = idx / 3;
                addStarkBtn(px + col * 64, t + 28 + row * 15, 62, 13, shortAbilityName(a), 0x10B981, -1,
                    () -> { SuitData sd = this.handler.getPrimarySuitData(); return sd != null && sd.hasAbility(a); },
                    () -> sendAction(StationActionPayload.TOGGLE_ABILITY, a.getId()));
            }
            if (totalPages > 1) {
                addStarkBtn(px, t + 121, 56, 13, "< PREV", 0x10B981, -1, () -> false, () -> { techPage = (techPage + totalPages - 1) % totalPages; rebuildWidgets(); });
                addStarkBtn(px + 60, t + 121, 70, 13, "PAGE " + (techPage + 1) + "/" + totalPages, 0x94A3B8, -1, () -> true, () -> {});
                addStarkBtn(px + 134, t + 121, 56, 13, "NEXT >", 0x10B981, -1, () -> false, () -> { techPage = (techPage + 1) % totalPages; rebuildWidgets(); });
            }
        } else if (activeTab == TAB_HALL) {
            SuitPreset[] presets = SuitPreset.values();
            int perPage = 10;
            int totalPages = Math.max(1, (presets.length + perPage - 1) / perPage);
            hallPage = Math.max(0, Math.min(hallPage, totalPages - 1));
            int start = hallPage * perPage;
            int end = Math.min(presets.length, start + perPage);
            for (int i = start; i < end; i++) {
                SuitPreset p = presets[i];
                int idx = i - start;
                int col = idx % 2, row = idx / 2;
                addStarkBtn(px + col * 97, t + 28 + row * 17, 93, 15, shortPresetName(p), p.getPaint().getGlowColor(), p.getPaint().getPrimaryColor(),
                    () -> { SuitData sd = this.handler.getPrimarySuitData(); return sd != null && sd.suitName().equals(p.getDisplayName()); },
                    () -> sendAction(StationActionPayload.APPLY_PRESET, p.getId()));
            }
            if (totalPages > 1) {
                addStarkBtn(px, t + 119, 56, 13, "< PREV", 0xF59E0B, -1, () -> false, () -> { hallPage = (hallPage + totalPages - 1) % totalPages; rebuildWidgets(); });
                addStarkBtn(px + 60, t + 119, 70, 13, "PAGE " + (hallPage + 1) + "/" + totalPages, 0x94A3B8, -1, () -> true, () -> {});
                addStarkBtn(px + 134, t + 119, 56, 13, "NEXT >", 0xF59E0B, -1, () -> false, () -> { hallPage = (hallPage + 1) % totalPages; rebuildWidgets(); });
            }
        }
    }

    private void addStarkBtn(int x, int y, int w, int h, String label, int accentRgb, int swatchRgb,
                             BooleanSupplier activeSupplier, Runnable onClick) {
        StarkButton btn = new StarkButton(x, y, w, h, label, accentRgb, swatchRgb, activeSupplier, b -> onClick.run());
        this.addDrawableChild(btn);
        dynamicButtons.add(btn);
    }

    private void sendAction(int type, String payload) {
        ClientPlayNetworking.send(new StationActionPayload(type, payload));
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (handleRgbSliderClick(click.x(), click.y())) return true;
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (handleRgbSliderClick(click.x(), click.y())) return true;
        return super.mouseDragged(click, deltaX, deltaY);
    }

    private boolean handleRgbSliderClick(double mx, double my) {
        if (activeTab != TAB_DESIGN) return false;
        SuitData suit = this.handler.getPrimarySuitData();
        if (suit == null) return false;

        int barX = this.x + 158;
        int barW = 140;
        int[] ys = {this.y + 84, this.y + 98, this.y + 112};
        int cur = colorChannel == 0 ? suit.getPrimaryColor() : (colorChannel == 1 ? suit.getSecondaryColor() : suit.getGlowColor());
        int r = (cur >> 16) & 0xFF, g = (cur >> 8) & 0xFF, b = cur & 0xFF;

        for (int i = 0; i < 3; i++) {
            if (mx >= barX - 2 && mx <= barX + barW + 2 && my >= ys[i] - 2 && my <= ys[i] + 10) {
                int val = Math.max(0, Math.min(255, (int) Math.round(((mx - barX) / barW) * 255.0)));
                if (i == 0) r = val;
                else if (i == 1) g = val;
                else b = val;
                int newRgb = (r << 16) | (g << 8) | b;
                sendAction(StationActionPayload.SET_CUSTOM_COLOR, colorChannel + ":" + String.format("%06X", newRgb));
                return true;
            }
        }
        return false;
    }

    @Override
    protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
        int l = this.x, t = this.y;

        // Movie-style translucent holographic glassmorphism panel + mouse-parallax Stark grid + live scan-beam!
        int pxShift = (int) Math.max(-6, Math.min(6, (mouseX - (l + backgroundWidth / 2)) * 0.025));
        int pyShift = (int) Math.max(-4, Math.min(4, (mouseY - (t + backgroundHeight / 2)) * 0.025));
        ctx.fill(l - 4, t - 4, l + backgroundWidth + 4, t + backgroundHeight + 4, 0x1638BDF8);
        ctx.fill(l - 2, t - 2, l + backgroundWidth + 2, t + backgroundHeight + 2, 0x2A38BDF8);
        ctx.fill(l, t, l + backgroundWidth, t + backgroundHeight, 0x82031224);
        // Subtle parallax blueprint grid lines
        for (int gx = l + 16 + pxShift; gx < l + backgroundWidth - 4; gx += 24) {
            ctx.fill(gx, t + 25, gx + 1, t + backgroundHeight - 2, 0x0D38BDF8);
        }
        for (int gy = t + 32 + pyShift; gy < t + backgroundHeight - 4; gy += 24) {
            ctx.fill(l + 2, gy, l + backgroundWidth - 2, gy + 1, 0x0D38BDF8);
        }
        // Rotating Arc Reactor holographic watermark behind right panel
        drawHoloRing(ctx, l + 238 + pxShift, t + 82 + pyShift, 44, 0x1E38BDF8);
        drawHoloRing(ctx, l + 238 + pxShift, t + 82 + pyShift, 28, 0x2422D3EE);
        int sweepY = t + 4 + (int) ((System.currentTimeMillis() / 16L) % Math.max(1, backgroundHeight - 8));
        ctx.fill(l + 1, sweepY, l + backgroundWidth - 1, sweepY + 3, 0x2838BDF8);
        for (int sy = t + 4; sy < t + backgroundHeight; sy += 4) {
            ctx.fill(l + 1, sy, l + backgroundWidth - 1, sy + 1, 0x0C38BDF8);
        }
        ctx.fill(l + 1, t + 1, l + backgroundWidth - 1, t + 24, 0xCC06162B);

        // Glowing vector borders + chamfered Stark corners
        drawBorder(ctx, l, t, backgroundWidth, backgroundHeight, 0xAA38BDF8);
        ctx.fill(l, t, l + 20, t + 2, 0xFF38BDF8);
        ctx.fill(l + backgroundWidth - 20, t, l + backgroundWidth, t + 2, 0xFF38BDF8);
        ctx.fill(l, t + backgroundHeight - 2, l + 20, t + backgroundHeight, 0xFF38BDF8);
        ctx.fill(l + backgroundWidth - 20, t + backgroundHeight - 2, l + backgroundWidth, t + backgroundHeight, 0xFF38BDF8);
        ctx.fill(l + 1, t + 24, l + backgroundWidth - 1, t + 25, 0x5538BDF8);
        ctx.fill(l + 6, t + 138, l + backgroundWidth - 6, t + 139, 0x4438BDF8);

        // Left slot rail
        ctx.fill(l + 6, t + 28, l + 61, t + 134, 0x88071324);
        drawBorder(ctx, l + 6, t + 28, 55, 106, 0x4438BDF8);

        // Center-Left 3D Holographic Chamber with rotating Stark HUD rings & live vertical laser scanner!
        int chX = l + 65, chY = t + 28, chW = 72, chH = 106;
        ctx.fill(chX, chY, chX + chW, chY + chH, 0xAA040F1E);
        drawHoloRing(ctx, chX + chW / 2, chY + chH / 2 - 4, 29, 0x3A38BDF8);
        drawHoloRing(ctx, chX + chW / 2, chY + chH / 2 - 4, 20, 0x4C22D3EE);
        int chScan = chY + 4 + (int) ((System.currentTimeMillis() / 22L) % (chH - 14));
        ctx.fill(chX + 2, chScan, chX + chW - 2, chScan + 2, 0x4438BDF8);
        drawBorder(ctx, chX, chY, chW, chH, 0x8838BDF8);
        ctx.fill(chX + 8, chY + chH - 12, chX + chW - 8, chY + chH - 9, 0xCC38BDF8);
        ctx.fill(chX + 16, chY + chH - 9, chX + chW - 16, chY + chH - 7, 0x88E0F2FE);

        if (this.client != null && this.client.player != null) {
            // Smooth interactive turntable: gentle orbital showcase sweep blended with cursor look!
            float turntableX = chX + chW / 2.0f + (float) Math.sin(System.currentTimeMillis() * 0.0014) * 34.0f;
            boolean cursorInChamber = mouseX >= chX && mouseX <= chX + chW && mouseY >= chY && mouseY <= chY + chH;
            float lookX = cursorInChamber ? (float) mouseX : turntableX;
            float lookY = cursorInChamber ? (float) mouseY : (chY + chH * 0.42f);
            InventoryScreen.drawEntity(ctx, chX + 2, chY + 4, chX + chW - 2, chY + chH - 10,
                32, 0.0625f, lookX, lookY, this.client.player);
        }

        for (Slot slot : this.handler.slots) {
            int sx = l + slot.x - 1, sy = t + slot.y - 1;
            ctx.fill(sx, sy, sx + 18, sy + 18, 0xAA0A192E);
            drawBorder(ctx, sx, sy, 18, 18, slot.id < 6 ? 0x8838BDF8 : 0x44475569);
        }

        ctx.drawTextWithShadow(this.textRenderer, "SUIT", l + 12, t + 26, 0xFF7DD3FC);
        ctx.drawTextWithShadow(this.textRenderer, "CORE", l + 37, t + 34, 0xFF38BDF8);
        ctx.drawTextWithShadow(this.textRenderer, "MOD", l + 39, t + 64, 0xFFF59E0B);

        int px = l + 142;
        SuitData suit = this.handler.getPrimarySuitData();
        ReactorData reactor = this.handler.getActiveReactorData();

        if (activeTab == TAB_CORE) {
            ctx.fill(px, t + 29, px + 190, t + 90, 0x88071324);
            drawBorder(ctx, px, t + 29, 190, 61, 0x4438BDF8);
            if (reactor != null) {
                int glow = 0xFF000000 | reactor.getTier().getGlowColor();
                boolean isPersonal = this.handler.getStationInventory().getStack(StarkArmorStationScreenHandler.SLOT_REACTOR).isEmpty()
                    && this.client != null && com.pachecows.ironcraft.reactor.PlayerReactorManager.hasPersonalReactor(this.client.player);
                String prefix = isPersonal ? "[PLAYER] " : "";
                ctx.drawTextWithShadow(this.textRenderer, prefix + reactor.getTier().getDisplayName(), px + 6, t + 34, glow);
                ctx.drawTextWithShadow(this.textRenderer,
                    String.format("%,d / %,d AE", reactor.energy(), reactor.getMaxEnergy()), px + 6, t + 46, 0xFFF8FAFC);

                int bx = px + 6, by = t + 57, bw = 178, bh = 7;
                ctx.fill(bx, by, bx + bw, by + bh, 0xFF0F172A);
                float pct = reactor.getMaxEnergy() > 0 ? Math.min(1f, (float) reactor.energy() / reactor.getMaxEnergy()) : 0f;
                int segs = 18, filled = Math.round(pct * segs), segW = (bw - (segs - 1)) / segs;
                for (int i = 0; i < segs; i++) {
                    int sx = bx + i * (segW + 1);
                    ctx.fill(sx, by + 1, sx + segW, by + bh - 1, i < filled ? glow : 0xFF1E293B);
                }
                StringBuilder mods = new StringBuilder();
                List<ReactorMod> modList = reactor.getMods();
                if (modList.isEmpty()) mods.append("No mods");
                else for (int i = 0; i < modList.size(); i++) {
                    if (i > 0) mods.append(" · ");
                    mods.append(modList.get(i).getDisplayName().split(" ")[0]);
                }
                ctx.drawTextWithShadow(this.textRenderer, String.format("+%,d/s | %s", reactor.getRechargePerSec(false), mods), px + 6, t + 70, 0xFF4ADE80);
                ctx.drawTextWithShadow(this.textRenderer, "Mod Slots: " + modList.size() + " / " + ReactorData.MAX_MODS, px + 6, t + 80, 0xFFFDE047);
            } else {
                ctx.drawTextWithShadow(this.textRenderer, "NO ARC CORE DETECTED", px + 6, t + 44, 0xFF94A3B8);
                ctx.drawTextWithShadow(this.textRenderer, "Insert Reactor or Chestplate.", px + 6, t + 58, 0xFF64748B);
            }
        } else if (activeTab == TAB_DESIGN) {
            if (suit != null) {
                SuitAlloy alloy = suit.getAlloy();
                var eng = com.pachecows.ironcraft.suit.SuitEngineering.analyze(suit, reactor);
                int gradeCol = eng.combatGrade().startsWith("S") ? 0xFFFACC15 : (eng.combatGrade().equals("A") ? 0xFF38BDF8 : 0xFF94A3B8);
                ctx.drawTextWithShadow(this.textRenderer,
                    alloy.getDisplayName().split(" ")[0] + " · " + eng.weightClass() + " · [" + eng.combatGrade() + "]",
                    px + 2, t + 45, gradeCol);

                // Live Power Budget Bar (MW) & Active Synergies!
                String pwrText = "PWR " + eng.powerUsedMw() + "/" + eng.powerBudgetMw() + "MW" + (eng.isOverloaded() ? "!" : "");
                ctx.drawTextWithShadow(this.textRenderer, pwrText, px + 2, t + 55, eng.isOverloaded() ? 0xFFEF4444 : 0xFF4ADE80);
                if (!eng.synergies().isEmpty()) {
                    var s0 = eng.synergies().get(0);
                    String synTxt = "★ " + s0.label + (eng.synergies().size() > 1 ? " +" + (eng.synergies().size() - 1) : "");
                    ctx.drawTextWithShadow(this.textRenderer, synTxt, px + 96, t + 55, 0xFF000000 | s0.color);
                } else {
                    ctx.drawTextWithShadow(this.textRenderer, "No Synergy", px + 132, t + 55, 0xFF64748B);
                }

                // Custom RGB Paint Mixer Box
                ctx.fill(px, t + 80, px + 190, t + 135, 0x88071324);
                drawBorder(ctx, px, t + 80, 190, 55, 0x4438BDF8);

                int cur = colorChannel == 0 ? suit.getPrimaryColor() : (colorChannel == 1 ? suit.getSecondaryColor() : suit.getGlowColor());
                int r = (cur >> 16) & 0xFF, g = (cur >> 8) & 0xFF, b = cur & 0xFF;

                drawRgbBar(ctx, px + 16, t + 84, 140, "R", r, 0xFFEF4444);
                drawRgbBar(ctx, px + 16, t + 98, 140, "G", g, 0xFF22C55E);
                drawRgbBar(ctx, px + 16, t + 112, 140, "B", b, 0xFF3B82F6);

                // Live 3-swatch strip + hex code
                ctx.fill(px + 6, t + 125, px + 56, t + 132, 0xFF000000 | suit.getPrimaryColor());
                ctx.fill(px + 60, t + 125, px + 110, t + 132, 0xFF000000 | suit.getSecondaryColor());
                ctx.fill(px + 114, t + 125, px + 148, t + 132, 0xFF000000 | suit.getGlowColor());
                ctx.drawTextWithShadow(this.textRenderer, String.format("#%06X", cur), px + 151, t + 124, 0xFFE2E8F0);
            } else {
                ctx.drawTextWithShadow(this.textRenderer, "Place Modular Armor in SUIT", px + 6, t + 72, 0xFF94A3B8);
                ctx.drawTextWithShadow(this.textRenderer, "slots to customize RGB paint.", px + 6, t + 84, 0xFF64748B);
            }
        }
    }

    private void drawRgbBar(DrawContext ctx, int x, int y, int w, String ch, int val, int color) {
        ctx.drawTextWithShadow(this.textRenderer, ch, x - 11, y, color);
        ctx.fill(x, y + 1, x + w, y + 8, 0xCC0F172A);
        int fill = Math.round((val / 255.0f) * w);
        ctx.fill(x, y + 1, x + fill, y + 8, color);
        // Slider knob
        ctx.fill(x + Math.max(0, fill - 1), y, x + Math.min(w, fill + 2), y + 9, 0xFFFFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, String.valueOf(val), x + w + 4, y, 0xFFCBD5E1);
    }

    private static void drawHoloRing(DrawContext ctx, int cx, int cy, int r, int color) {
        double rot = (System.currentTimeMillis() % 7000L) / 7000.0 * Math.PI * 2.0;
        for (int i = 0; i < 28; i++) {
            if (i % 7 == 0) continue;
            double a = rot + i * (Math.PI * 2.0 / 28.0);
            int px = cx + (int) Math.round(Math.cos(a) * r);
            int py = cy + (int) Math.round(Math.sin(a) * r);
            ctx.fill(px, py, px + 2, py + 2, color);
        }
    }

    @Override
    protected void drawForeground(DrawContext ctx, int mouseX, int mouseY) {
        ctx.drawTextWithShadow(this.textRenderer, "J.A.R.V.I.S.", 8, 9, 0xFF7DD3FC);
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

    private static class StarkButton extends ButtonWidget {
        private final String labelText;
        private final int accentRgb;
        private final int swatchRgb;
        private final BooleanSupplier activeSupplier;

        public StarkButton(int x, int y, int w, int h, String label, int accentRgb, int swatchRgb,
                           BooleanSupplier activeSupplier, PressAction onPress) {
            super(x, y, w, h, net.minecraft.text.Text.literal(label), onPress, DEFAULT_NARRATION_SUPPLIER);
            this.labelText = label;
            this.accentRgb = accentRgb;
            this.swatchRgb = swatchRgb;
            this.activeSupplier = activeSupplier;
        }

        @Override
        protected void drawIcon(DrawContext ctx, int mouseX, int mouseY, float delta) {
            boolean active = activeSupplier.getAsBoolean();
            boolean hovered = this.isHovered();
            int x = this.getX(), y = this.getY(), w = this.getWidth(), h = this.getHeight();

            int bg = active ? 0xBB0A2E44 : (hovered ? 0xCC112640 : 0x99061222);
            int border = active ? (0xFF000000 | accentRgb) : (hovered ? 0xCC7DD3FC : 0x5538BDF8);

            ctx.fill(x, y, x + w, y + h, bg);
            drawBorder(ctx, x, y, w, h, border);

            if (swatchRgb >= 0) {
                ctx.fill(x + 2, y + 2, x + 6, y + h - 2, 0xFF000000 | swatchRgb);
            } else if (active) {
                ctx.fill(x + 1, y + 1, x + 4, y + h - 1, 0xFF000000 | accentRgb);
            }

            var tr = MinecraftClient.getInstance().textRenderer;
            int textColor = active ? 0xFFFFFFFF : (hovered ? 0xFFE0F2FE : 0xFFCBD5E1);
            int maxW = Math.max(8, swatchRgb >= 0 ? w - 12 : w - 6);
            String shown = tr.getWidth(labelText) > maxW ? tr.trimToWidth(labelText, maxW) : labelText;
            int textX = swatchRgb >= 0 ? x + 9 : x + (w - tr.getWidth(shown)) / 2;
            int textY = y + (h - 8) / 2 + 1;
            ctx.drawTextWithShadow(tr, shown, textX, textY, textColor);
        }
    }

    private static String shortWeaponName(SuitWeapon w) {
        return switch (w) {
            case REPULSOR -> "Repulsor";
            case UNIBEAM -> "Unibeam";
            case MICRO_MISSILES -> "Missiles";
            case WRIST_LASER -> "Laser";
            case ENERGY_BLADE -> "Blade";
            case EMP_PULSE -> "EMP Pulse";
            case CRYO_BEAM -> "Cryo Beam";
            case SONIC_DISRUPTOR -> "Sonic";
            case PLASMA_CANNON -> "Plasma";
            case SHOULDER_MINIGUN -> "Minigun";
            case TANK_BUSTER -> "TankBstr";
            case ORBITAL_STRIKE -> "Orbital";
            case ARC_WHIP_LASH -> "Arc Whip";
            case TEN_RINGS_BEAM -> "10 Rings";
            case FLAMETHROWER -> "Flamer";
            case REPULSOR_SHOTGUN -> "Scatter";
            case CLUSTER_BOMB -> "Jericho";
            case GRAVITY_BEAM -> "Graviton";
            case GAMMA_UNIBEAM -> "GammaBeam";
            case PROTON_CANNON -> "Proton";
            case MICRO_DARTS -> "Darts";
            case SONIC_CANNON -> "SonicCan";
            case SHOCK_TASER -> "Taser";
            case ACID_SPRAY -> "AcidJet";
            case HOMING_SWARM -> "Swarm6x";
            case THERMAL_LANCE -> "ThrmLnc";
            case VIBRANIUM_WAVE -> "VibWave";
            case NANO_HAMMER -> "Hammer";
            case NANO_SHIELD_BASH -> "RamDash";
            case FREEZE_NOVA -> "CryoNova";
            case DARK_MATTER_RAY -> "DarkRay";
            case PHOTON_CANNON -> "Photon";
            case EMP_MISSILE -> "EMPMisl";
            case NANITE_SWARM -> "Nanites";
            case BIFROST_BEAM -> "Bifrost";
            case ANTIMATTER_NOVA -> "AntiMtr";
        };
    }

    private static String shortAbilityName(SuitAbility a) {
        return switch (a) {
            case FLIGHT -> "Flight";
            case JARVIS_HUD -> "HUD";
            case ENERGY_SHIELD -> "Shield";
            case STEALTH_CLOAK -> "Stealth";
            case HULKBUSTER_SERVOS -> "Hulk";
            case LIFE_SUPPORT -> "LifeSup";
            case THERMAL_OPTICS -> "Optics";
            case NANO_REPAIR -> "NanoFix";
            case LIGHTNING_ABSORB -> "VoltCap";
            case COMBAT_AI -> "AI";
            case NANO_MEDBAY -> "Medbay";
            case MAGNETIC_TRACTOR -> "Magnet";
            case HYDRO_THRUSTERS -> "Hydro";
            case EMERGENCY_OVERDRIVE -> "Ovrdrv";
            case ARC_DEFLECTOR -> "Tesla";
            case VIBRANIUM_ABSORB -> "VibBrst";
            case QUANTUM_PHASE -> "Phase";
            case REINFORCED_PLATING -> "Armor+";
            case REACTIVE_SHIELD -> "R-Shield";
            case PROJECTILE_DEFLECTOR -> "Deflect";
            case AEGIS_DOME -> "Aegis";
            case JET_DASH -> "JetDash";
            case POWER_PUNCH -> "Punch+";
            case MINING_LASER -> "Excav";
            case AUTO_FEEDER -> "Feed";
            case LAVA_WALKER -> "Magma";
            case SONAR_PULSE -> "Sonar";
            case SHOCK_AURA -> "Shock";
            case KINETIC_BOOTS -> "Stomp";
            case SELF_REPAIR_II -> "NanoII";
            case TELEPORT_BLINK -> "Blink";
            case PHOENIX_PROTOCOL -> "Phoenix";
            case GODBUSTER_OVERCLOCK -> "GodBstr";
            case AUTO_TURRET -> "Turret";
            case CRIT_TARGETING -> "Crit+";
            case VAMPIRIC_NANITES -> "Siphon";
            case BLAST_IMMUNITY -> "NoBlast";
            case OVERCHARGE_LOOP -> "CDReset";
            case OMEGA_PROTOCOL -> "Omega";
        };
    }

    private static String shortPresetName(SuitPreset p) {
        return switch (p) {
            case MARK_I -> "Mark I";
            case MARK_III -> "Mark III";
            case MARK_V -> "Mark V";
            case MARK_VII -> "Mark VII";
            case HULKBUSTER -> "Hulkbuster";
            case MARK_LXXXV -> "Mark LXXXV";
            case WAR_MACHINE -> "War Machine";
            case IRON_PATRIOT -> "Iron Patriot";
            case SILVER_CENTURION -> "Silver Cent.";
            case STEALTH_MK_XV -> "Stealth XV";
            case SUPERIOR_IRON_MAN -> "Superior IM";
            case GODKILLER_URU -> "Iron Destr.";
            case MARK_XLII -> "Mark XLII";
            case BLEEDING_EDGE -> "Bleed Edge";
            case MODEL_PRIME -> "Model Prime";
            case THORBUSTER -> "Thorbuster";
            case GODBUSTER -> "Godbuster";
            case RESCUE -> "Rescue XLIX";
            case INFINITE_ULTRON -> "Inf. Ultron";
            case MARK_XLVI -> "Mark XLVI";
            case STARBOOST -> "Starboost";
            case HEARTBREAKER -> "Heartbrkr";
            case WAR_MACHINE_MK1 -> "WarMach I";
            case MODEL_42_BLACK_GOLD -> "Model 42";
            case IRON_MAN_2020 -> "IM 2020";
            case MARK_L -> "Mark L";
            case IGOR -> "Igor XXXVIII";
            case IRON_GOD -> "Iron God";
            case MARK_IV -> "Mark IV";
            case IRON_SPIDER -> "Iron Spider";
        };
    }
}
