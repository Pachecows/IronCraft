package com.pachecows.ironcraft.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Interactive Holographic Stark Industries Field Manual (In-Game Guide):
 * 6 clean tabs explaining Survival Progression, Keybinds & Flight, Multiblocks,
 * J.A.R.V.I.S. Voice Commands, Marvel Bosses & 500k Citadels, and Stark Gadgets!
 */
public class StarkManualScreen extends Screen {
    private static final String[] TABS = {"START HERE", "CONTROLS", "MULTIBLOCKS", "J.A.R.V.I.S.", "BOSSES", "GADGETS"};
    private int activeTab = 0;

    public StarkManualScreen() {
        super(Text.literal("STARK OS // FIELD MANUAL"));
    }

    @Override
    protected void init() {
        super.init();
        int w = Math.min(370, this.width - 24);
        int h = Math.min(230, this.height - 24);
        int left = (this.width - w) / 2;
        int top = (this.height - h) / 2;

        int tabW = (w - 20) / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            this.addDrawableChild(ButtonWidget.builder(Text.literal(TABS[i]), b -> this.activeTab = idx)
                .dimensions(left + 10 + i * tabW, top + 24, tabW - 2, 16)
                .build());
        }
        this.addDrawableChild(ButtonWidget.builder(Text.literal("CLOSE"), b -> this.close())
            .dimensions(left + w - 58, top + h - 22, 48, 16)
            .build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int w = Math.min(370, this.width - 24);
        int h = Math.min(230, this.height - 24);
        int l = (this.width - w) / 2;
        int t = (this.height - h) / 2;

        // Holographic translucent glass panel (drawn before super.render so buttons appear on top; no duplicate renderBackground blur!)
        ctx.fill(0, 0, this.width, this.height, 0x77020812);
        ctx.fill(l - 2, t - 2, l + w + 2, t + h + 2, 0x4438BDF8);
        ctx.fill(l, t, l + w, t + h, 0xD8040F1D);
        // Glowing cyan border
        int border = 0xFF38BDF8;
        ctx.fill(l, t, l + w, t + 1, border);
        ctx.fill(l, t + h - 1, l + w, t + h, border);
        ctx.fill(l, t, l + 1, t + h, border);
        ctx.fill(l + w - 1, t, l + w, t + h, border);
        // Header bar
        ctx.fill(l + 1, t + 1, l + w - 1, t + 20, 0xAA082038);
        ctx.drawTextWithShadow(this.textRenderer, "STARK INDUSTRIES // IRONCRAFT v7.2 FIELD MANUAL", l + 10, t + 6, 0xFF38BDF8);
        ctx.drawTextWithShadow(this.textRenderer, "BY PACHECOWS", l + w - 78, t + 6, 0xFFE6B83A);

        // Render buttons without calling super.renderBackground() a second time
        for (var drawable : this.children()) {
            if (drawable instanceof net.minecraft.client.gui.Drawable d) {
                d.render(ctx, mouseX, mouseY, delta);
            }
        }

        // Content area
        int cx = l + 14;
        int cy = t + 48;
        String[] lines = getLinesForTab(activeTab);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            int color = line.startsWith(">") ? 0xFFE6B83A : (line.startsWith("-") ? 0xFF7DD3FC : 0xFFE2E8F0);
            ctx.drawTextWithShadow(this.textRenderer, line, cx, cy + i * 12, color);
        }

        ctx.drawTextWithShadow(this.textRenderer, "TAB " + (activeTab + 1) + "/" + TABS.length + "  ·  " + TABS[activeTab],
            l + 12, t + h - 16, 0xFF64748B);
    }

    private static String[] getLinesForTab(int tab) {
        return switch (tab) {
            case 0 -> new String[]{
                "> SURVIVAL PROGRESSION (ZERO TO IRON GOD)",
                "1. Mine Palladium Ore (Overworld) & Vibranium Ore (Deepslate).",
                "2. Craft the Stark Fabrication Table to build Circuits, Alloys & Cores.",
                "3. Craft an Arc Reactor (Mk.I -> Quantum) & Reactor Upgrade Mods.",
                "4. Open the Stark Armor Station [CORE tab] to IMPLANT your",
                "   personal Arc Reactor directly into your chest!",
                "5. Forge Modular Iron Armor (Helmet/Chest/Legs/Boots) & customize",
                "   Alloy, Frame (Standard/Heavy/Hulkbuster), RGB Paint & FX!",
                "6. Craft 3D Weapon & Tech Modules and install them at the Station.",
                "- Tip: Watch out for Palladium Toxicity on Mk.I/II — drink",
                "  Chlorophyll Elixir or upgrade to Vibranium (Tier 3+)!"
            };
            case 1 -> new String[]{
                "> SUIT KEYBINDS & AERODYNAMIC FLIGHT",
                "- [F] Fire Active Weapon (HOLD for continuous beams/minigun!)",
                "- [R] Open MCU Radial Weapon Wheel (instant weapon switching)",
                "- [V] Toggle Flight Thrusters   |   [Z] Cycle Normal/Fast/Supersonic",
                "- [G] Toggle Hard-Light Shield  |   [C] Toggle Stealth Cloak",
                "- [B] Toggle Block Destruction  |   [X] Activate Suit Ultimate",
                "- [H] Nanotech Suit Transform / Summon Nearest Armor Stand Suit",
                "> PRO FLIGHT MANEUVERS:",
                "- Air-Brake: Hold Sneak while flying fast to brake immediately.",
                "- 3-Point Landing: Dive fast downward & hit ground for shockwave!",
                "- Ocean Skimming: Sprint across water in Suit Boots to skim!",
                "- Sky-Docking: Fly to Y>=250 & Sneak to dock with Veronica!"
            };
            case 2 -> new String[]{
                "> 3D TRANSFORMING MULTIBLOCKS (WITH HOLOGRAMS)",
                "- Right-click any controller block to display a 3D Ghost Blueprint",
                "  (hovering over ghost blocks shows Jade-style block names!).",
                "1. PARTICLE ACCELERATOR (Synthesize Vibranium & New Element):",
                "   Build the ring with Accelerator Coils & Prism Emitter Pillars.",
                "2. VERONICA ORBITAL LAUNCH PAD (42-Block Sky Battleship!):",
                "   Build with Launch Deck Plating & Orbital Exhaust Vents.",
                "   Launch Veronica to unlock Hulkbuster/Custom Orbital Drops!",
                "3. HALL OF ARMOR GANTRY (Avengers Equip Animation):",
                "   Build with Stark Titanium Floor & Gantry Servo Bases.",
                "   Links all Stark Armor Stands within 50+ blocks!"
            };
            case 3 -> new String[]{
                "> INTERACTIVE J.A.R.V.I.S. CHAT VOICE COMMANDS",
                "Type 'jarvis <command>' in chat (or switch AI: friday/edith/ultron):",
                "- jarvis status        : Full Reactor, Suit & Veronica report",
                "- jarvis scan          : Orbital deep-scan for ores & threats",
                "- jarvis locate        : Exact coords of Ultron's 500k End Citadels",
                "- jarvis house party   : Launch all linked Armor Stand suits!",
                "- jarvis clean slate   : Detonate orbital fireworks on hostiles",
                "- jarvis war machine   : Summon autonomous War Machine ally",
                "- jarvis rescue        : Summon autonomous Rescue XLIX ally",
                "- jarvis profile 1/2/3 : Switch Assault / Stealth / Supersonic",
                "- jarvis hand          : Emergency Veronica replacement drop",
                "- jarvis party         : Stark Expo laser & firework lightshow!"
            };
            case 4 -> new String[]{
                "> 7 MARVEL BOSSES & WORLD STRUCTURES",
                "- Bosses: Iron Monger, Whiplash, Crimson Dynamo, Titanium Man,",
                "  The Mandarin, Ultron Prime, and Secret Boss Infinite Ultron!",
                "- Ultron Prime's 4 Mega Citadels generate in THE END at:",
                "  (0, 72, +-500,000) and (+-500,000, 72, 0) — colossal loot!",
                "- Far-From-Spawn Boss Mega Fortresses spawn past 2,500 blocks",
                "  from Overworld spawn (Infinite Ultron past 10,000 blocks).",
                "- Explore Overworld Octagonal Stark Domes, Stark Towers (with",
                "  working Repulsor Elevators & DUM-E!), and S.H.I.E.L.D.",
                "  Sky-Helicarriers floating at Y=142 for rare suit capsules!"
            };
            default -> new String[]{
                "> ICONIC STARK GADGETS & WORKSHOP TECH",
                "- E.D.I.T.H. Glasses: Right-click = 5-target drone laser strike;",
                "  Shift+Right-click = 64m Satellite X-Ray Recon!",
                "- Quantum Time-GPS: Shift+Click to anchor, Click to warp back!",
                "- Stark Repulsor Elevator: Click to ascend 48m, Shift+Click down.",
                "- Stark Boost Rings: Fly through rings in the sky for Mach boost!",
                "- DUM-E Workshop Robot: Puts out fire & hands you free supplies!",
                "- Endgame Nano-Gauntlet, 3D Nano Greatsword, Arc Battery Cells,",
                "  Stark Supply Flares, Forcefield Dome, Quantum Pads & Turrets!"
            };
        };
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
