# Changelog

All notable changes to **IronCraft** (by **Pachecows**) are documented in this file.

This project adheres to [Semantic Versioning](https://semver.org/) (`MAJOR.MINOR.PATCH`).

---

## [9.6.0] - 2026-12-26 — "NATIVE .LITEMATIC & .SCHEM SCHEMATIC LOADER"
### Added
- **Built-In `.litematic` & `.schem` Schematic Loader (`LitematicSchematicLoader`):**
  - Zero-dependency native Litematica (`.litematic`) and Sponge v2/v3 (`.schem`) parser built directly into IronCraft using Minecraft's GZIP/NBT reader — no Litematica or WorldEdit mod required!
  - Automatically replaces any of IronCraft's 9 structures in-game with zero commands when a matching schematic is placed in either:
    1. **User Override Folder:** `<minecraft>/config/ironcraft/schematics/<structure_id>.litematic` (or `.schem`)
    2. **Bundled Mod Resources:** `data/ironcraft/schematics/<structure_id>.litematic` (or `.schem`)
  - Supported structure IDs: `stark_tower`, `malibu_mansion`, `shield_helicarrier`, `boss_mega_castle`, `cyber_citadel`, `iron_monger_foundry`, `stark_research_campus`, `ultron_end_citadel`, `veronica_space_station`.
  - Streams loaded schematics through `MegaBaseBuilder`'s progressive 4,500-blocks/tick queue so even 200k+ block schematics spawn smoothly with zero lag.

## [9.5.1] - 2026-12-26 — "VERONICA ORBITAL ALTITUDE, SPAWN OFFSET & SINGLETON FIX"
### Fixed
- **Overworld Veronica Altitude (`Y = 465`):** Raised Veronica's fixed Overworld sky height above the `Y = 450` Low Earth Orbit transition threshold so you never fly through her when ascending to space.
- **Safe Panoramic Orbit Arrival:** Crossing into `ironcraft:low_orbit` now teleports you **160 blocks away** at `Y = 196` facing toward the 241×241 Ring-City so you never spawn inside the structure.
- **Single Unique Veronica Station (No Copies):** Locked `low_orbit` to one unique Veronica Space Station (both in `SuitTickHandler` and in `MegaBaseBuilder` + `veronica_space_station` structure_set) so duplicate copies never spawn.

## [9.5.0] - 2026-12-26 — "200,000+ BLOCK TITAN-SCALE MEGA-BUILDS"
### Changed
- **Scaled ALL 9 IronCraft Structures to 200,000+ Blocks Each (`MegaBaseBuilder`):**
  - **Boss Mega-Castle (`115×115 × 68m`):** Deep 11-block mountain plinth, 4-block-thick 16m outer curtain wall, 8 round bastion towers, 65×65 inner curtain wall, and 31×31 × 68m Central Keep (~220k+ blocks).
  - **Hermitcraft Cyber-Citadel (`121×121 × 112m`):** 121×121 terraced octagonal foundation, 55×55 brutalist lower citadel, 96m tapered central cyber-spire, 4 outer energy pylons, and 3 colossal floating orbital rings (~220k+ blocks).
  - **MCU Avengers / Stark Tower (`95×95 × 165m`):** 95×95 Manhattan city-block plaza with 4 illuminated reflecting pools, 145m sculpted glass & white diagonal exoskeleton skyscraper, 31×23 cantilevered landing pad, 8 elevator floors, and twin spires to `Y+165` (~230k+ blocks).
  - **Infinite Ultron Final Boss End Citadel (`115×115 × 92m`):** 115×115 concentric Black/Red/Orange/Yellow End arena with deep 20m inverted obsidian keel, 8 titanic 88m wrench monoliths, massive obsidian-gold chains, and 4 colossal 52m hanging inverted-cone spires (~240k+ blocks).
  - **S.H.I.E.L.D. Avenger-Class Helicarrier (`165×105 × 44m`):** 165-block-long × 53-wide flight deck with deep 16m armored hull & 2-deck hangar bay, 4 parked Quinjets, 4 gargantuan 27-block VTOL turbine rotors, and 26m Command Bridge Island with 44m radar mast (~240k+ blocks).
  - **Tony Stark's Malibu Cliffside Estate (`105×85`):** Sculpted coastal stone/sandstone cliffside promontory, 2-story underground glass-fronted 10-Bay Hall of Armor (`r=30`), 3-story curved white/glass Malibu Rotunda, cantilevered West Infinity Pool Wing, and grand ocean takeoff terrace (~235k+ blocks).
  - **Veronica Orbital Ring-City Spaceship (`241×241 × 133m`):** Thickened 6-layer armored outer ring hull and 5-layer inner saucer core with open space moat, 24 illuminated radial spoke bridges, sloped outer hangars, dense metropolis tiers, and 5 colossal blue ion cones (~250k+ blocks).
  - **Sector 16 Iron Monger Heavy Industrial Foundry (`105×105 × 62m`):** 105×105 industrial compound, 73×55×28m steel foundry hangar, dual yellow/black overhead gantry cranes, and 4 colossal 62m brick/basalt/copper smokestacks (~230k+ blocks).
  - **Stark Research Campus (`95×95 × 42m`):** 95×95 illuminated landing campus with deep 16-block foundation, 45×45 curved geodesic glass-and-quartz ribbed dome, and massive radiating research wing hangars (~220k+ blocks).
- Increased `MegaBaseBuilder.BLOCKS_PER_TICK` to `4500` so every 200k+ block Titan build assembles smoothly without lag.

## [9.4.0] - 2026-12-26 — "EQUIPPABLE 3D E.D.I.T.H. TACTICAL GLASSES HELMET"
### Added
- **E.D.I.T.H. Glasses Now Equippable as a Helmet (`ModItems` & `EdithGlassesItem`):**
  - Added native `EquipmentSlot.HEAD` equippability so you can wear Tony Stark's E.D.I.T.H. Glasses directly in the Helmet slot while keeping Right-Click Drone Strike and Shift+Right-Click Satellite Recon!
  - **3D Aviator Sunglasses Model (`IronSuitMesh.renderEdithGlasses`):** Renders brushed titanium-silver aviator frames, temple arms, and glowing blue-cyan AR lenses directly on the player's face.
  - **E.D.I.T.H. Tactical AR HUD (`JarvisHudOverlay`):** Wearing E.D.I.T.H. Glasses activates a sleek blue-tinted Tactical AR HUD with live target lock, range/HP scanner, heading compass, and `"E.D.I.T.H. TACTICAL AR · ONLINE"` telemetry even without wearing an Iron Man suit.

## [9.3.0] - 2026-12-26 — "NATIVE /LOCATE STRUCTURE SUPPORT FOR ALL BUILDS"
### Added
- **Full Native `/locate structure ironcraft:<name>` Support (`IronCraftStructure` & `IronCraftStructures`):**
  - Registered custom 1.21.11 `StructureType` (`ironcraft:mega_structure`) and lightweight `StructurePieceType` (`ironcraft:mega_marker`) wired directly into `MegaBaseBuilder` via thread-safe worldgen queueing.
  - Added native data-driven `worldgen/structure` & `worldgen/structure_set` definitions for all **9 massive IronCraft builds**:
    - `/locate structure ironcraft:stark_research_campus` (Overworld)
    - `/locate structure ironcraft:stark_tower` (Overworld)
    - `/locate structure ironcraft:malibu_mansion` (Overworld)
    - `/locate structure ironcraft:cyber_citadel` (Overworld)
    - `/locate structure ironcraft:shield_helicarrier` (Overworld)
    - `/locate structure ironcraft:boss_mega_castle` (Overworld)
    - `/locate structure ironcraft:iron_monger_foundry` (Overworld — ultra-rare)
    - `/locate structure ironcraft:ultron_end_citadel` (The End)
    - `/locate structure ironcraft:veronica_space_station` (Low Earth Orbit dimension)

## [9.2.0] - 2026-12-26 — "ALL STRUCTURES MASSIVE & ARCHITECTURAL OVERHAUL"
### Changed
- **Stark Outposts → Monumental 45×45 Geodesic Stark Research Campuses (`queueStarkResearchCampus`):** Replaced small outposts with a 45×45 illuminated landing plaza, perimeter floodlight pylons, a 29×29 curved geodesic glass-and-quartz ribbed dome, dual symmetrical wing hangars, and rooftop comms spire.
- **MCU Stark / Avengers Tower → 115-Block Monumental Skyscraper (`queueMegaStarkTower`):** Scaled up to a 41×41 Manhattan plaza with illuminated reflecting pools, sweeping diagonal white exoskeleton trusses, 7 Space/Shift Repulsor Elevator floors, a massive 21×17 cantilevered Iron Man landing deck with angled support struts, asymmetric penthouse, and twin 19-block spires reaching `Y + 115`.
- **Tony Stark's Malibu Cliffside Estate (`queueMalibuMansion`):** Expanded to a 65×55 multi-wing estate featuring a sweeping 2-story curved glass rotunda, a cantilevered **West Infinity Pool Wing**, grand ocean takeoff balcony, and a massive 2-story underground **10-Bay Hall of Armor** garage.
- **S.H.I.E.L.D. Sky-Helicarrier → 115×73 Avenger-Class Carrier (`queueMegaHelicarrier`):** Scaled up to 115 blocks long × 73 wingspan with dual angled flight runways, 2 parked Quinjet silhouettes on deck, hollow 8-block-deep hangar bay, 4 colossal 19-block VTOL turbine rotors, and an 18-block Command Bridge Island with 30m radar mast.
- **Infinite Ultron Final Boss End Citadel (`queueUltronMegaCitadel`):** Scaled up to a colossal **91×91 × 78-block** fortress with 8 titanic 74-block Black/Red/Orange/Yellow wrench monoliths, massive obsidian-gold chains, 4 colossal 42-block hanging inverted-cone spires, and a 55-block-wide concentric arena.

## [9.1.0] - 2026-12-26 — "241x241 RING-CITY VERONICA SPACESHIP"
### Changed
- **Rebuilt Walkable Veronica Orbital Space Station to Exact Ring-City Reference Architecture (`241×241` diameter × `133` blocks tall!):**
  - **241×241 Outer Habitation Ring (`r = 100..120`)** separated from the inner city by an **Open Space Moat (`r = 74..100`)**.
  - **24 Illuminated Radial Spoke Bridges** spanning the open void between the inner saucer and **24 sculpted sloped white-and-orange outer hangar superstructures**.
  - **149×149 Inner Saucer City Core (`r = 0..74`)** packed with 4 concentric stepped tiers of sloped white/gray/orange sci-fi skyscrapers and dark recessed street canyons.
  - **Broad Brutalist White & Orange Central Citadel Spire (`Y = 1..56`)** with glowing vertical energy channels and 4 corner antenna spires reaching `Y + 68`.
  - **2 Crisp Tangentially-Oriented Floating Golden-Amber Orbital Beacon Rings** (`r = 40` at `Y+44` and `r = 114` at `Y+26`).
  - **32-Block Ribbed Dark-Slate & Orange Underbelly** with 12 structural buttress ribs, **giant Red central thruster bell**, and **5 colossal glowing blue-cyan ion plasma cones** (up to 32 blocks long!).
  - Increased `MegaBaseBuilder.BLOCKS_PER_TICK` to `3500` for rapid, smooth progressive assembly.

## [9.0.2] - 2026-12-26 — "FIXED-WORLD SHADED VERONICA SATELLITE"
### Fixed
- **Veronica Orbital Satellite Fixed in World Space:** Anchored Veronica permanently at her launched world coordinates `(orbitX, orbitY, orbitZ)` in the Overworld instead of following the player or drifting across the sky.
- **Opaque Shaded 3D Capital Ship Rendering:** Switched Veronica's hull from additive `RenderLayers.lightning()` (which washed her out into a bright white silhouette) to opaque shaded `IronSuitMesh.solidLayer()` (titanium-white, dark-slate, gold hazard stripes, red trim) with a separate `emissiveLayer()` pass for glowing cyan thrusters, bridge window, and amber drop-pod bay.

## [9.0.1] - 2026-12-26 — "UI BUTTON OVERFLOW FIX"
### Fixed
- **Stark Armor Station 3D Back Attachment Button Overflow:** Shortened label to crisp dynamic `"3D BACK: AERO FLAPS / NANO WINGS / CANNON RACK / IRON SPIDER"` and added automatic width-safe text trimming inside `StarkButton` so no button label can ever spill past its border.

## [9.0.0] - 2026-12-26 — "NEXT-GEN VISUAL, PBR & HOLOGRAPHIC OVERHAUL"
### Visual, 3D & UI Overhaul
- **Procedural Studio-Lit 32×32 PBR Block Textures & 64×64 Armor Atlas:**
  - Rebaked all **32 Stark block & ore textures** at 32×32 HD resolution with 3-point studio directional lighting, Blinn-Phong metallic specular highlights, micro-bevels, brushed titanium grain, ambient occlusion grooves, and glowing recessed cyan/amber/emerald LED channels.
  - Upgraded `armor_panel.png` to a **64×64 studio-lit machined titanium plate** with subtle panel seams and micro-rivets so every 3D Iron Man suit gleams with realistic metallic shading.
- **Living Animated 3D Machines & Hall of Armor Stands (`StarkMachineRenderer` & `StarkArmorStandRenderer`):**
  - **Giant Arc Reactor:** Counter-rotating copper-gold induction turbine coils, 4 heavy containment struts, pulsing palladium core, and animated horizontal plasma arcs jumping across the core.
  - **Particle Accelerator:** 4 orbiting high-speed emerald plasma packets racing around the 3×3 prism torus + pulsing incandescent New Element core.
  - **Stark Defense Turret:** Redesigned twin-barrel railgun turret with armored red/gold housing, cooling collars, glowing optical eye, and top red sensor mast.
  - **Stark Forcefield Generator:** Triple-axis counter-rotating gyroscopic energy rings around a vertical containment spire.
  - **Stark Holo-Table:** Expanding live radar sweep ring, bobbing tactical markers, and detailed holographic Stark Tower silhouette.
  - **Stark Armor Stand (Hall of Armor):** 4 glowing vertical holographic bay columns, overhead gantry light ring, recessed floor spotlight disc, and a live sweeping vertical diagnostic scanner ring.
- **Cinematic MCU Visor HUD & 3D Radial Weapon Wheel (`JarvisHudOverlay` & `WeaponWheelScreen`):**
  - Added curved peripheral MCU helmet visor framing with **smooth head-turn inertia** and a top-center **Stark OS v9.0 / Low Earth Orbit / Supersonic Telemetry Strip**.
  - Upgraded the Spider-Man/Iron-Man radial **Weapon Wheel** to render **actual 3D sculpted weapon module items** inside every slice and inside the center holographic hub.
- **Holographic Glassmorphism Stark OS Screens (`StarkArmorStationScreen` & `StarkFabricationScreen`):**
  - Added **mouse-parallax holographic blueprint grids**, rotating Arc Reactor watermarks, glowing outer bloom, and an **interactive 3D Suit Turntable** with live vertical laser scanline inside the Armor Station chamber.
- **Volumetric Flight & Combat VFX (`Attack3DRenderer`):**
  - Added a real-time **3D Translucent Supersonic Mach Vapor Cone** + twin wingtip contrails when flying in Supersonic mode.
  - Added a glowing **3D Orange-Gold Atmospheric Re-Entry Plasma Heat Shield** when traversing upper atmosphere / Low Earth Orbit (`Y >= 250`).
  - Upgraded **Unibeam** with spiraling volumetric **double-helix plasma ribbons**.

## [8.5.0] - 2026-12-26 — "TITAN-CLASS 165x165 VERONICA SPACE STATION"
### Changed
- **Scaled Veronica Orbital Space Station to True Titan-Class Proportions (`165×165` diameter × `124` blocks tall, ~95,000+ blocks!):**
  - **165×165 circular saucer promenade** studded with **24 perimeter white-and-orange hangar superstructures**.
  - **4 concentric stepped sci-fi city tiers** with skyline towers rising to a **76-block Central Citadel Spire** + 4 needle antennas.
  - **2 massive floating dotted golden-amber orbital beacon halo rings** (`radius 34` & `radius 66`).
  - **24-block sculpted dark-slate & orange underbelly hull**, 18-block Red central thruster bell, and **5 gigantic 24-block-long glowing Blue-Cyan ion plasma thruster cones** underneath!
  - **7-level Space/Shift Repulsor Elevators**, full Stark Command Suite, **8 orbiting Vibranium/Palladium Asteroids** at radius 104, and boosted `MegaBaseBuilder` streaming to **1,200 blocks/tick** for smooth zero-lag assembly!

---

## [8.4.0] - 2026-12-26 — "FLOATING SAUCER VERONICA SPACE STATION" EDITION
### Changed
- **Redesigned Walkable Veronica Orbital Space Station (`MegaBaseBuilder.queueVeronicaSpaceStation`, ~26,000+ blocks, 65×65 diameter!):**
  - Transformed the Low Earth Orbit Veronica Station into a colossal **multi-tiered floating sci-fi saucer city**:
    - Wide **65×65 circular White/Gray promenade disc** studded with **12 perimeter white-and-orange hangar pods**.
    - **3 concentric stepped sci-fi city decks** rising to a **central 26-block White & Orange Command Spire** with 4 glowing comms antennas.
    - **2 floating dotted golden-amber orbital beacon halo rings** hovering above the station!
    - Sculpted dark-slate & orange underbelly hull with a **Red central thruster bell** and **5 roaring glowing Blue-Cyan ion plasma thruster cones** underneath!
    - Fully walkable with 5-level Space/Shift Repulsor Elevators, Giant Arc Reactor, Supercharger, Holo-Table, DUM-E, Armor Station, Sky Boost Ring & 6 orbiting Vibranium/Palladium Asteroids.
  - Also buildable anytime via `jarvis build veronica` (or `jarvis build station`).

---

## [8.3.0] - 2026-12-26 — "ALL-3D DIRECTIONAL MACHINES & TURRETS" EDITION
### Changed
- **Every Functional Stark Block is Now Directional (`DirectionalStarkBlock` + `FACING`):**
  - Added horizontal facing placement, rotation, mirroring, and `facing=north/east/south/west` blockstates to all **15 previously non-directional Stark blocks**: *Stark Defense Turret*, *Stark Armor Station*, *Stark Fabrication Table*, *Stark Holo-Table*, *Stark Supercharger*, *Giant Arc Reactor*, *Forcefield Generator*, *Quantum Pad*, *Repulsor Elevator*, *DUM-E Robot*, *Sky-Highway Boost Ring*, *Holo-Pedestal*, *Hall of Armor Gantry Controller*, *Veronica Launch Pad*, and *Particle Accelerator*!
- **Sculpted Multi-Part 3D Block Models & 64×64 HD 4-Material Atlases:**
  - Redesigned *Stark Defense Turret* (armored tripod + twin laser cannon barrels + optical sensor + side capacitors), *Stark Armor Station* (angled glowing holo-screen + blueprint top), *Stark Fabrication Table* (overhead 3D laser-fabricator gantry arch), *Stark Holo-Table* (floating holographic rings), *Stark Supercharger* (copper Tesla induction coils + plasma column), *Giant Arc Reactor*, *Forcefield Generator* (angled emitter fins + shield crystal), *Quantum Pad*, *Repulsor Elevator*, and all 3 Multiblock Controllers with `"parent": "minecraft:block/block"` so they render cleanly in 3D both in-world and in the hotbar!

---

## [8.2.0] - 2026-12-26
### Changed
- **Redesigned End Final Boss Mega-Citadel for Infinite Ultron (Six Infinity Stones):**
  - Replaced Ultron Prime with the true **Final Boss — Infinite Ultron (Six Stones)** inside all 4 Cardinal 500k End Mega-Citadels!
  - Completely redesigned the End Mega-Citadel (~24,000+ blocks) in **Black, Red, Orange & Yellow** modeled after the iconic **8-Wrench-Monolith + Chained 4-Hanging-Cone Mega-Base**:
    - **8 colossal 46-block-tall angular outward-bent Wrench Monoliths** in a grand circle framed in Obsidian/Black Concrete with blazing Red/Orange/Yellow cores and Gold trim.
    - **4 giant inverted-cone stalactite spires** suspended high above the central arena by massive diagonal Obsidian & Gold chains!
    - Geometric concentric Black/Red/Orange/Yellow central boss arena with Giant Arc Reactor, Superchargers & 4 Vault Chests.
### Fixed
- **Boss Bases No Longer Kill Their Own Boss:** Removed player-allied `STARK_DEFENSE_TURRET` blocks from Infinite Ultron's End Citadel, Boss Mega-Castles, and Sector 16 Iron Monger Foundry so bosses are never shot by their own base!

---

## [8.1.0] - 2026-12-26
### Added
- **Sector 16 — Iron Monger Heavy Industrial Foundry & Arc Reactor Plant (`MegaBaseBuilder.queueIronMongerFoundry`, ~16,500+ blocks):**
  - Dedicated *Iron Man (2008)* heavy industrial mega-base exclusively for **Iron Monger (Obadiah Stane)**:
    - 53×53 concrete security yard with perimeter fencing, 37×29 steel foundry hangar with sawtooth skylight roof, **4 towering 34-block smokestack chimneys**, yellow-and-black **overhead industrial gantry crane**, Blast Furnaces, Copper piping, Defense Turrets, and a recessed **Sector 16 Giant Arc Reactor turbine pit** right in the center floor!
  - **Ultra-Rare World Generation:** Only spawns beyond **4,000 blocks from Overworld spawn** at **`1 in 12,000` chunks** (strictly respecting the 320-block global spacing). Also testable via `jarvis build monger` / `jarvis build sector16`.

---

## [8.0.1] - 2026-12-26
### Changed
- **Space & Shift Stark Repulsor Elevator Controls (`StarkElevatorBlock` + `SuitTickHandler`):**
  - Stand on any Stark Repulsor Elevator Pad and press **SPACE (Jump)** to zip **UP** to the next floor, or tap **SHIFT (Sneak)** to zip **DOWN** to the floor below (up to 48 blocks, with edge-triggered cooldown so you move cleanly 1 floor per press)!
- **Strict 320-Block Structure Spacing & Much Higher Rarity (`StarkStructureGenerator`):**
  - Enforced a minimum **320-block (20-chunk) separation** between all Overworld structures so builds never spawn too close together.
  - Increased spawn rarity across the board (~6× rarer Overworld structures, `1 in 3,200` chunks for Landmarks/Vaults, `1 in 6,500` chunks for Far-From-Spawn Boss Mega-Castles, and expanded spawn-chunk exclusion to `±12` chunks).

---

## [8.0.0] - 2026-12-26 — "AVENGERS: COSMIC FRONTIER" EDITION
### Added
- **Living Low Earth Orbit Space Frontier (`MegaBaseBuilder.queueVeronicaSpaceStation`):**
  - Entering `ironcraft:low_orbit` now generates a full **Walkable Veronica Orbital Space Station** (pressurized octagonal glass hub, 4 giant blue solar array wings, Giant Arc Reactor, Supercharger, Holo-Table, DUM-E, Defense Turret, Sky Boost Ring) surrounded by **6 Drifting Space Asteroids** packed with mineable **Vibranium Ore, Palladium Ore & Amethyst**!
- **Modular 3D Armor Cosmetics (`SuitFinishManager`, `IronSuitMesh`, `StarkArmorStationScreen`):**
  - Customize your suit's 3D silhouette right in the Stark Armor Station `DESIGN` tab:
    - **Arc Reactor Chest Core Shape (`C:`):** *Auto*, *Circle (Mk.III)*, *Triangle (Mk.VI)*, *Hexagon (Mk.LXXXV)*, or *Broad Heartbreaker Core*.
    - **3D Back Attachments:** *Aero Flight Flaps*, *Endgame Nano-Wings*, *Heavy Over-Shoulder Cannon Rack*, or *Iron Spider 4 Golden Mechanical Waldoes*!
- **Battle-Damaged Cracked Visor HUD (`JarvisHudOverlay`):**
  - Heavy combat damage (helmet durability `<45%` or HP `<35%`) cracks the corners of your J.A.R.V.I.S. visor glass with spiderweb fractures, crimson damage vignette, and a flickering `VISOR INTEGRITY CRITICAL` warning!
- **Tony Stark's Malibu Cliffside Mansion & 7-Bay Underground Hall of Armor (`MegaBaseBuilder.queueMalibuMansion`):**
  - Iconic curved white-concrete & reinforced-glass cliffside mansion above a glass-walled underground Malibu Garage with 7 Armor Stand bays, DUM-E, Holo-Table, Fabrication Table, Armor Station, Supercharger, 4-floor Elevators & ocean takeoff deck (generates naturally as a rare landmark + `jarvis build malibu`)!
- **Dynamic Vibranium Meteor Crashes & Multi-Phase Boss Fights:**
  - Night-time **Vibranium Meteors** streak down into the Overworld (or trigger anytime via `jarvis meteor`), leaving a smoking magma/obsidian crater with **Vibranium Ore**!
  - **Phase 2 Boss Escalations (<50% HP):** *Ultron Prime* enters *Phase II: Age of Ultron* (Speed II + rapid 19-DMG beams), *Iron Monger* enters *Phase II: Overheated Berserk* (Strength II + rapid rockets), and *The Mandarin* cycles elemental *Ten Rings* modes (Inferno Fire / Cryo Freeze / Vortex Wither)!
- **Multiplayer Flight Sync & Avengers Co-Op Commands:**
  - Upgraded `PlayerFlightTiltMixin` & `BipedFlightPoseMixin` to track per-player flight angles so **every player on a multiplayer server** sees each other's horizontal flight tilt, superhero poses, and sculpted teardrop thrusters!
  - `jarvis send suit <player>` — Mid-air emergency suit transfer onto a friend (*Iron Man 3* style)!
  - `jarvis share energy` — Wirelessly beams `+15,000 AE` to allied players within 32m!

---

## [7.6.1] - 2026-12-26
### Changed
- **Sculpted 3D Limb-Locked Teardrop Thruster Plumes (`IronSuitMesh`):**
  - Attached 8-sided 4-stage sculpted teardrop-to-needle golden-cream repulsor plumes directly to the 3D armor's **palms and boot soles** (white-hot cream emitter bulb -> pale gold mid-cone -> sharp golden-amber needle spike + inner white plasma core + fluted rib shading).
  - Locked rigidly to the armor's arms and legs so they track every tilt, banking roll, bent knee, and flight mode seamlessly (scaling longer from Normal Hover -> Fast Cruise -> Supersonic Mach).

---

## [7.6.0] - 2026-12-26 — "CINEMATIC FLIGHT ANIMATIONS" EDITION
### Changed
- **Full-Body Horizontal Flight Tilt & Smooth Banking (`PlayerFlightTiltMixin`):**
  - Smoothly tilts the **entire player body horizontal** (`78°–84°`) in Fast & Supersonic flight with climb/dive pitch tracking and aerodynamic turn-banking roll!
- **3 Iconic Movie & Comic Flight Poses (`BipedFlightPoseMixin`):**
  - **Normal Hover:** Upright dynamic hover stance with outward stabilizing palms and heroic bent left knee.
  - **Fast Cruise:** Classic horizontal Iron Man torpedo pose with head craned forward and **both arms swept straight back** along the hips.
  - **Supersonic Mach:** Iconic superhero **fist-forward Mach pose** with right fist punching straight ahead and left arm swept back!
- **3D Glowing Golden-White Hand & Boot Thruster Flame Cones (`Attack3DRenderer`):**
  - Renders tapered 3D golden-white repulsor plasma cones shooting directly from your suit's boots and palms in all 3 flight modes!

---

## [7.5.0] - 2026-12-26 — "LOW EARTH ORBIT SPACE DIMENSION" EDITION
### Added
- **Custom Low Earth Orbit / Space Dimension (`ironcraft:low_orbit`):**
  - Fly above **`Y = 450`** in the Overworld to seamlessly cross the Kármán Line into **Low Earth Orbit** — a pitch-black starry space dimension with Zero-G physics (`Slow Falling` + `Jump Boost III`) and an auto-generated **Orbital Stark Docking Platform** (with Giant Arc Reactor, Supercharger & Holo-Table)!
  - Descend below **`Y = 40`** in Low Earth Orbit to smoothly re-enter Earth's Overworld at `Y = 340` with fiery re-entry plasma particles!
- **Lethal Space Vacuum & Stratosphere Hypoxia:**
  - Any Survival player above **`Y = 260`** in the Overworld or anywhere in **Low Earth Orbit** who is **NOT wearing a complete, powered, space-capable Iron Man suit** (full 4-piece Modular Suit with powered Arc Reactor + *Life Support* module, space-grade alloy like *Nanotech / Vibranium-Steel / Symbiote / Uru / Mysterium*, or *Starboost*) now rapidly freezes and suffocates (`2 hearts/sec` freeze/vacuum damage + Wither II + Nausea)!

---

## [7.4.0] - 2026-12-26
### Added
- **3D Space-Engineers-Style Auto Cargo Rocket Liftoff Animation (`VeronicaLaunchPadBlock` + `Attack3DRenderer`):**
  - Launching Veronica from the Veronica Orbital Launch Pad now triggers a full **6-second 3D animated rocket launch** modeled after the Space Engineers Auto Cargo Rocket:
    - Bulbous white & dark-charcoal paneled payload fairing nosecone, ribbed white/black main booster fuselage, 4 side-mounted booster pods with fiery orange-gold engine nozzles, and roaring plasma exhaust plumes!
    - Includes ignition pad vibration, expanding smoke & flame shockwave rings, and smooth accelerating ascent 145 blocks into orbit!

---

## [7.3.0] - 2026-12-26
### Changed
- **Colossal 69-Block S.H.I.E.L.D. Sky-Helicarrier (`MegaBaseBuilder.queueMegaHelicarrier`, ~16,000+ blocks):**
  - Expanded the Sky-Helicarrier into a massive **69-block-long, 45-block-wingspan** naval sky-carrier with a tapered armored Gray/Light Gray Concrete hull, Black Concrete asphalt flight deck, Yellow/White runway markings, 6-layer Polished Deepslate underbelly keel, **4 giant 13-block-wide circular VTOL rotor turbines**, a walkable **Lower Hangar Bay** (with Holo-Table, DUM-E, Armor Station & Repulsor Elevator), a multi-story **Starboard Command Bridge Tower** with radar mast, 4 Defense Turrets, and a bow Sky-Highway Boost Ring!
  - Summonable anytime via `jarvis build helicarrier` (or `jarvis build carrier`).
- **Authentic Thematic Block Palettes Across All Mega-Structures:**
  - **Mega-Castles:** Upgraded to authentic Stone Bricks, Deepslate Tiles, Polished Andesite roads, Dark Oak wooden approach bridges, Sea Lanterns, and lore-accurate villain accents (Iron Blocks, Polished Basalt, Red Nether Bricks, Dark Prismarine, Gilded Blackstone, Crying Obsidian).
  - **Cyber-Citadel:** Upgraded to sleek Smooth Quartz, White Concrete, Polished Deepslate, Cyan Terracotta, Reinforced Glass, and Sea Lanterns.
  - **Ultron 61×61 End Mega-Citadel:** Replaced raw solid Redstone Blocks with Obsidian, End Stone Bricks, Polished Blackstone Bricks, Red Nether Bricks, Shroomlights, and Red Stained Glass.

---

## [7.2.8] - 2026-12-26
### Changed
- **Balanced Structure & Mega-Base Loot (No More Free Endgame Gear!):**
  - **Common Outposts:** Now contain starter supplies (`Stark Circuits`, `Raw Palladium`, `Iron/Copper`, `Chlorophyll Elixir`, and occasional `Arc Battery Cell`) instead of free Arc Reactors & weapons.
  - **Rare Research Labs:** Contain `Palladium/Gold-Titanium`, `Arc Battery`, and a chance for 1 Tier 1–2 mod/module; Armor Stands hold only 1 salvaged Mark I/III piece.
  - **Legendary Vaults / Towers / Helicarriers:** Contain `Gold-Titanium/Vibranium`, `Circuits`, `Arc Batteries`, and rare chances for `Nanotech` or Tier 2–3 mods (removed free Quantum Reactors, Veronica Beacons, Mark LXXXV Capsules, and Orbital Strike). Armor Stands hold 1–2 salvaged Mark IV/V/VII pieces.
  - **Mega-Castles, Cyber Citadels & Ultron 500k End Citadels:** Rewarding high-tier alloy/component vaults (`Vibranium`, `Nanotech`, rare `Uru`, Tier 3–4 mods) without giving away free Quantum Cores, E.D.I.T.H. Glasses, Nano-Swords, or full Mark LXXXV suits.
  - **Stark Orbital Supply Flare:** Rebalanced to drop useful field alloys, circuits, and batteries without free endgame Uru/Nanotech.

---

## [7.2.7] - 2026-12-26
### Fixed
- **Arc Reactor Core Right-Click Consumption:** Right-clicking an Arc Reactor Core to implant it now always consumes the item from your hand (in both Survival and Creative), safely returning any previously implanted core to your inventory in Survival.

---

## [7.2.6] - 2026-12-26
### Fixed
- **Stark OS Field Manual Crash Fix:** Removed duplicate `renderBackground()` call in `StarkManualScreen` that caused Minecraft 1.21.11's `"Can only blur once per frame"` crash when opening the Stark OS Field Manual tablet.

---

## [7.2.5] - 2026-12-26
### Fixed
- **Transparent Stark Reinforced Glass:** Converted `STARK_REINFORCED_GLASS` to `TransparentBlock` with full glass block properties (internal face culling, no suffocation/vision blocking), registered it on `BlockRenderLayer.TRANSLUCENT` via `BlockRenderLayerMap`, and replaced its opaque texture with a crisp 32×32 semi-transparent ARGB cyan-tinted Stark glass texture with titanium frame and diagonal glare highlights!

---

## [7.2.4] - 2026-12-26
### Fixed
- **Missing BlockItem Translation Keys:** Added `.useBlockPrefixedTranslationKey()` to `ModBlocks.registerBlock` and added `item.ironcraft.*` entries for `stark_elevator`, `stark_trophy_pedestal`, `stark_dume_bot`, and `stark_boost_ring` in `en_us.json` so zero raw translation keys appear anywhere in tooltips or Creative tabs.
- **3D Isometric Block Icons in Inventory/Hotbar:** Added `"parent": "minecraft:block/block"` to `stark_trophy_pedestal`, `stark_dume_bot`, and `stark_boost_ring` so they render at the proper isometric 3D block angle in the hotbar and inventory instead of flat straight-on.

---

## [7.2.3] - 2026-12-26
### Fixed
- **Strict Weapon Cooldown Enforcement:** Fixed an issue where pressing or holding the fire key (`F`) on continuous weapons bypassed the per-weapon cooldown in `SuitCombatHandler.fireContinuousWeapon` and `IronCraftClient`. Both client and server now strictly block firing until the weapon's cooldown has fully elapsed.

---

## [7.2.2] - 2026-12-26
### Changed
- **Movie-Accurate Vibranium Kinetic Wave (`VIBRANIUM_WAVE`):**
  - Now absorbs incoming damage into a per-player **Vibranium Kinetic Charge** pool (with live purple spark & HUD charge % feedback).
  - Firing `VIBRANIUM_WAVE` before absorbing at least **15 damage** deals **0 damage** and alerts you with your current charge (`X / 15 DMG`).
  - Once charged (`>= 15 DMG`, up to `60 DMG` max), firing discharges all stored kinetic energy in a massive purple shockwave whose **damage, knockback, and blast radius scale up to 4.0×** based on how much damage you absorbed!

---

## [7.2.1] - 2026-12-26
### Fixed
- **Water Rendering Behind Fired Weapons:** Moved `Attack3DRenderer` from `WorldRenderEvents.AFTER_ENTITIES` (which ran before translucent terrain/water and caused glowing weapon beams to occlude water behind them) to `WorldRenderEvents.END_MAIN` with an explicit `RenderLayers.lightning()` flush so water, ice, and stained glass render cleanly behind all weapon fire!

---

## [7.2.0] - 2026-12-26 — "COLOSSAL MEGA-BASES & CASTLES" EDITION
### Added
- **Progressive Multi-Thousand-Block Mega-Base Engine (`MegaBaseBuilder`):**
  - Streams **350 blocks/tick** asynchronously so massive **14,000–24,000+ block castles and sci-fi mega-bases** assemble smoothly with **zero world-loading freeze or TPS stall**!
- **4 Colossal Mega-Base Architectures (Inspired by Iconic Minecraft Castles & Hermitcraft Mega-Bases):**
  - **Concentric Mega-Castle Fortress (55×55, ~15,000+ blocks):** Outer 10-block fortified curtain wall with walkable parapet & crenellations, 4 circular corner bastion towers with pointed roofs, twin-tower gatehouse & fortified approach bridge, inner 31×31 high curtain wall, and a commanding **36-block-tall Central Keep** with 4-floor Repulsor Elevators, Giant Arc Reactor, Defense Turrets, 3 Legendary Vault Chests & Boss!
  - **Hermitcraft-Style Cyber-Citadel with Dual Floating Orbital Rings (57×57, 52m tall, ~18,000+ blocks):** Brutalist octagonal base citadel, 48-block tapering central cyber-spire, **two colossal counter-tilted floating orbital halo rings**, 4 cardinal docking bridge arms with Sky-Highway Boost Rings, 5-floor Elevators, DUM-E, Holo-Table, Forcefield Dome & Mark LXXXV Armor Stand!
  - **Colossal 60-Block MCU Stark Tower Mega-Skyscraper (~14,000+ blocks):** True skyscraper scale with 5 elevator-linked floors, cantilevered Iron Man landing deck, asymmetric penthouse spire, DUM-E, Holo-Table, Giant Arc Reactor, Turrets & Sky Boost Ring!
  - **Ultron Prime's 61×61 Floating End Mega-Castle Citadel (~22,000+ blocks):** Upgraded Ultron's 4 cardinal 500k End Citadels with an inverted obsidian pyramid keel, 61×61 obsidian-crimson curtain wall, 4 sweeping **44-block curved crimson spire buttresses**, and a **giant levitating crimson energy sphere** over the throne dais!
- **On-Demand Mega-Base Builder Command:**
  - Type `jarvis build castle`, `jarvis build citadel`, `jarvis build tower`, or `jarvis build ultron` in chat to watch any 15,000–22,000 block mega-build assemble live in front of you!

---

## [7.1.0] - 2026-12-26 — "STARK GARAGE & SKY-HIGHWAY" EDITION
### Added
- **Interactive Holographic Stark OS Field Manual (`stark_manual`):**
  - Sculpted 3D holographic glass tablet craftable with 1 Book + 1 Redstone (and right at the top of the Creative tab).
  - Opens a sleek 6-tab holographic Stark OS GUI (`START HERE`, `CONTROLS`, `MULTIBLOCKS`, `J.A.R.V.I.S.`, `BOSSES`, `GADGETS`) so players have every recipe tip, keybind, flight maneuver, voice command, and boss coordinate right inside Minecraft!
- **DUM-E — Tony Stark's Beloved Workshop Robot Arm (`stark_dume_bot`):**
  - Sculpted 3D hydraulic robot arm complete with mechanical claws and his iconic red mini fire-extinguisher!
  - Right-click when **on fire** and DUM-E instantly sprays white extinguisher foam, puts you out, and grants 15s Fire Resistance!
  - Otherwise, DUM-E cheerfully hands you a free *Chlorophyll Elixir*, *Stark Circuit*, *Redstone*, or *Golden Apple* with classic Malibu Garage humor (and spawns inside every newly generated **Stark Tower**!).
- **Stark Sky-Highway Repulsor Boost Rings (`stark_boost_ring`):**
  - Sculpted 3D glowing cyan-and-gold sky-hoop blocks! Place them in the sky to build Iron Man flight obstacle courses or high-speed air-highways between bases.
  - Flying within 3.5 blocks triggers an instant **Mach Surge** launch, restores `+5,000 AE` to your personal Arc Reactor, clears supersonic thruster heat, and flashes a 3D sonic ring!
- **30 Pre-Made Suits Milestone (+2 Fan-Favorite Suits):**
  - **Mark IV (*Iron Man 2* — Stark Expo Classic)** and **Iron Spider (*Item-17A*, *Infinity War*)** with new `IRON_SPIDER_GOLD` metallic finish!

---

## [7.0.0] - 2026-12-26 — "INFINITY SAGA" EDITION
### Added
- **Tony Stark's E.D.I.T.H. Tactical Glasses (`edith_glasses` — *Spider-Man: Far From Home*):**
  - Sculpted 3D translucent-cyan aviator glasses!
  - `Right-Click`: Calls down a **5-target E.D.I.T.H. Orbital Combat Drone Laser Strike** on the nearest hostiles within 40 blocks with a new spoken voice line.
  - `Shift + Right-Click`: Activates **Satellite X-Ray Recon**, highlighting all living threats within 64 blocks!
- **Avengers: Endgame Quantum Time-GPS Wristband (`quantum_time_gps`):**
  - Sculpted 3D white/crimson Quantum Wristband! `Shift + Right-Click` locks a **Quantum Temporal Anchor**, and `Right-Click` opens a swirling 3D **Quantum Tunnel** to warp straight back to your anchor with a spoken voice confirmation!
- **Stark Expo Holographic Trophy Pedestal (`stark_trophy_pedestal`):**
  - Sculpted 3D titanium-cyan museum pedestal block; right-click to cycle glowing 3D Stark Expo holographic beams & schematics!
- **Repulsor Ocean Water-Skimming:**
  - Sprinting across water while wearing Modular Iron Man Boots with *Flight* or *Hydro Thrusters* now lets you skim cleanly across the ocean surface with spray and blue thruster wakes!
- **3 New Iconic Suits (28 Total Pre-Made Suits!) + 2 New Finishes:**
  - **Mark L (*Avengers: Infinity War*):** Nanotech suit with *Nano-Hammer*, *Nano-Shield Bash*, *Plasma Cannon*, *Energy Blade*, and *Homing Swarm*.
  - **Mark XXXVIII (*Igor* — *Iron Man 3*):** Hulkbuster-scale heavy lifting steel-blue armor (`IGOR_BLUE` paint!) with *Nano-Hammer*, *Sonic Cannon*, *Kinetic Boots*, and *Power Punch*.
  - **Cosmic Iron God (*Iron Man 2022 Comics*):** Power-Cosmic gold-violet armor (`COSMIC_IRON_GOD` paint!) with *Antimatter Nova*, *Bifrost Beam*, *Photon Cannon*, *Omega Protocol*, and *Phoenix Protocol*.
- **Full 3D Sculpted Models for 18 More Gadgets & Boss Cores (130+ Full-3D Items Total!):**
  - Upgraded *Mark V Briefcase*, *Suit Deployment Capsule*, *Veronica Beacon*, *Stark Workshop Pod*, *CAD Blueprint Holodisk*, *S.H.I.E.L.D. Tactical Datapad*, *Threat Raid Beacon*, *Chlorophyll Detox Vial*, and all **7 Villain Boss Summon Cores** to sculpted 3D models with `gui_light: side`!
- **2 New Spoken Voice Clips (27 Total!):** `edith_strike.wav` and `quantum_jump.wav`.

---

## [6.2.0] - 2026-12-26 — "STARK INDUSTRIES 3D MASTERPIECE"
### Added
- **Full 3D Sculpted Models & HD Material Atlases for 72 More Items (112 Total Full-3D Items in Hand + Hotbar!):**
  - **All 5 Arc Reactors (`arc_reactor_*`):** Sculpted 3D octagonal chest cores with 45° angled induction coils, gold copper bridges, and glowing multi-layered plasma crystal rings.
  - **All 26 Reactor Upgrade Mods (`mod_*`):** Sculpted 3D holographic Stark microchips with gold edge-connector pins, metallic heat-spreaders, and color-coded glowing capacitors.
  - **All 39 Suit Tech Modules (`tech_module_*`):** Sculpted 3D miniature Stark hardware pods with angled titanium clamps, dorsal antennas, and glowing holographic emitters.
  - **3D Emergency Arc Battery Cell & Stark Orbital Supply Flare** with `gui_light: side` directional shading.
- **Stark Orbital Supply Drop Flare (`stark_supply_flare`):**
  - Right-click to call down a 3D orbital supply beam from the sky that deploys a **Stark Supply Crate** packed with Gold-Titanium, Vibranium, Arc Batteries, Stark Circuits, Reactor Mods, and a chance for Nanotech/Uru!
- **3 New Iconic Movie & Comic Suits (25 Total Pre-Made Suits!):**
  - **War Machine Mk.I (*Iron Man 2*):** Heavy ballistic gunmetal classic with Minigun, Tank Buster, Micro-Missiles, and Jericho Cluster Bomb.
  - **Model 42 (*Black & Gold* — *Marvel NOW!*):** New sleek `BLACK_GOLD_NOW` obsidian & liquid-gold armor with Repulsor Shotgun, Plasma Cannon, Thermal Lance, and Quantum Phase.
  - **Iron Man 2020 (*Arno Stark* — Marvel Comics):** Heavy silver-crimson overdrive suit with Vibranium Wave, Sonic Cannon, Photon Cannon, and Overcharge Loop.
- **New J.A.R.V.I.S. Chat Voice Commands + 3 New Spoken Voice Clips (25 Total!):**
  - `jarvis clean slate` / `jarvis self destruct`: Triggers *Iron Man 3*'s **Clean Slate Protocol**, obliterating nearby hostiles in golden orbital fireworks!
  - `jarvis party`: Launches a neon **Stark Expo Laser & Firework Lightshow** around you!
- **Enriched Legendary Stark Vault Loot:** Vault chests in Stark Towers, Orbital Vaults, and Boss Mega Citadels now also contain *Emergency Arc Battery Cells*, *Stark Orbital Supply Flares*, and a rare chance for the *3D Nanotech Energy Greatsword*.

---

## [6.1.0] - 2026-12-26
### Changed
- **Complete Sculpted 3D Redesign of All 40 Weapons (In-Hand + Hotbar/Inventory):**
  - Replaced all 36 modular Suit Weapon models and all 4 standalone handheld weapons (`stark_nano_sword`, `nano_gauntlet`, `whiplash_arc_whip`, `mandarin_ten_rings`) with **13 bespoke multi-part 3D archetypes** (10–18 sculpted elements each with angled geometry, glowing energy cores, cooling vents, scopes, and barrels).
  - **Custom 64×64 4-Material HD Texture Atlases** per weapon separating brushed primary armor plating, gold-titanium trim, dark gunmetal mechanics, and luminous plasma energy cores.
  - **3D Directional Hotbar & Inventory Shading (`gui_light: side`):** Tuned first-person, third-person (right & left hand), ground, item-frame, and isometric hotbar transforms so every weapon pops out cleanly in 3D.
  - **3D Endgame Nano-Gauntlet:** Upgraded from flat 2D to a fully sculpted 3D crimson-gold gauntlet complete with articulated fingers, thumb, and all **6 individual colored Infinity Stones** in raised gold settings.

---

## [6.0.0] - 2026-12-26 — "STARK LEGACY" EDITION
### Added
- **3 New Iconic MCU Pre-Made Suits (22 Total Pre-Made Suits!) + 2 New Metallic Finishes:**
  - **Mark XLVI (*Captain America: Civil War*):** Rapid-Cycler & Bio-Sync tactical combat armor with Micro-Missiles, Sonic Disruptor, EMP Pulse, and Precision Crit Targeting.
  - **Mark XXXIX (*Starboost / Gemini* — *Iron Man 3*):** High-altitude orbital white/obsidian space suit with Graviton Stabilizer, Solar Array, Cryo Coolant, Photon Cannon, and Gravity Beam.
  - **Mark XVII (*Heartbreaker* — *Iron Man 3*):** Heavy Artillery RT-Class suit with Plasma Focuser, Overclock Core, Unibeam, Gamma Unibeam, and Tank Buster.
- **Stark Repulsor Elevator Pad (`stark_elevator`):**
  - Right-click to ascend up to 48 blocks vertically to the next aligned Elevator Pad; `Shift + Right-Click` to descend, with a 3D cyan repulsor beam and spoken J.A.R.V.I.S. confirmation.
  - Automatically installed linking all 3 floors inside every newly generated **Stark Tower Skyscraper**.
- **Handheld 3D Nanotech Energy Greatsword (`stark_nano_sword`):**
  - Sculpted 3D crimson-gold & hard-light plasma greatsword model; right-click unleashes a 3D sweeping plasma crescent wave that scales with your personal Arc Reactor tier.
- **Portable Emergency Arc Battery Cell (`arc_battery_cell`):**
  - Consumable field power pack that instantly injects `+25,000 AE` (up to 125% overcharge) into your personal Arc Reactor with a spoken J.A.R.V.I.S. alert.
- **4 New Spoken J.A.R.V.I.S. Voice Lines (22 Total Spoken Clips):**
  - Automatic **Dimension Entry Alerts** when stepping into **The Nether** (thermal shielding engaged) or **The End** (scanning 500km cardinal sectors for Ultron Prime), plus **Elevator** and **Emergency Battery** voice confirmations.
- **Thunderstorm Auto-Lightning Overcharge:**
  - Standing outdoors during a thunderstorm with *Lightning Absorption* or *Kinetic Dynamo* automatically channels ambient lightning into your personal Arc Reactor (`+15,000 AE` up to 150% overcharge) — inspired by *The Avengers (2012)*.
- **First-Person Hard-Light Energy Shield HUD Shimmer:**
  - Activating your suit's Energy Shield (`G`) now renders a pulsing hard-light energy rim around the edges of your J.A.R.V.I.S. helmet visor.
### Changed
- **Stark Arc Supercharger Upgrade:** Right-clicking a Supercharger now also **repairs 50% durability** on all worn Modular Iron Man Armor pieces in addition to 150% Arc Reactor overcharge.
- **JEI / REI / EMI Integration:** Added full standard crafting recipes & Stark Fabrication Table recipes for `stark_elevator`, `stark_nano_sword`, and `arc_battery_cell`.

---

## [5.3.0] - 2026-12-26
### Changed
- **Complete Architectural Redesign of Every World Structure (`StarkStructureGenerator`):**
  - **Stark Outposts, Research Labs & Orbital Vaults:** Replaced plain boxes with chamfered **octagonal sci-fi domes**, stepped glass skylight roofs, glowing floor runway strips, airlock entry frames, and roof comms antenna spires.
  - **Stark Tower Skyscraper:** Redesigned into an iconic asymmetrical **MCU Avengers Tower silhouette** with a cantilevered overhanging Iron Man landing pad, tapered penthouse spire, glowing vertical cyan trims, and rooftop Giant Arc Reactor.
  - **S.H.I.E.L.D. Sky-Helicarrier:** Sculpted double-deck aircraft carrier with a 3-layer armored underbelly keel, tapered bow, **4 outrigger turbine nacelle rings**, yellow runway stripes, and a starboard glass Command Bridge Island Tower with radar mast.
  - **Ultron Prime's 500k End Mega Citadels:** Massive **octagonal floating war-citadel** with an inverted-pyramid obsidian keel underneath, 4 inward-curving **24-block jagged crimson spire buttresses**, and a **levitating crimson energy crystal** suspended above the throne dais.
  - **Far-From-Spawn Boss Mega Fortresses:** Redesigned into chamfered octagonal citadels with stepped dome crowns and 4 corner bastion watchtowers.

---

## [5.2.0] - 2026-12-26
### Added
- **Ultron Prime's 4 Cardinal Mega Citadels in The End (`±500,000` blocks N/S/E/W):** Colossal 29×29 obsidian-titanium floating fortresses with 4 towering 22-block crimson spires, 4 Defense Turrets, a central Giant Arc Reactor, 2 Superchargers, 4 Legendary Vault Chests, and **Ultron Prime** at `(0, 72, ±500000)` and `(±500000, 72, 0)` in The End.
- **Rare Far-From-Spawn Boss Mega Bases (>2,500 blocks from Overworld spawn, 1 in 2,400 chunks):** Dedicated 15×15 themed Mega Bases with roof turrets, Giant Arc Reactors, and 2 Vault Chests for **Iron Monger**, **Whiplash**, **Crimson Dynamo**, **Titanium Man**, **The Mandarin**, and ultra-rare **Infinite Ultron** (>10,000 blocks from spawn).
- **`jarvis locate` Chat Command:** Reports the exact End coordinates of Ultron Prime's 4 Mega Citadels and Boss Mega Base intel.

---

## [5.1.1] - 2026-12-26
### Fixed
- **World Loading Performance Fix:** Eliminated cross-chunk cascading during world creation/loading in `StarkStructureGenerator` by centering all structures strictly inside single 16×16 chunks (`+8, +8`), skipping initial spawn chunks, and throttling structure placement to at most 1 structure every 4 ticks after a player joins the world.

---

## [5.1.0] - 2026-12-26
### Added
- **Stark Base Forcefield Dome Generator (`stark_forcefield_generator`):** Projects a 3D glowing cyan energy dome that repels and zaps hostile mobs within 16 blocks.
- **Dynamic Animated Suit Finishes (`FX:` button in Stark Armor Station `DESIGN` tab):** Cycle live animated 3D armor glow shaders — *Arc Pulse*, *Vibranium Pulse*, *Molten Core*, and *Holographic Chroma*.
- **Stark Quantum Teleportation Pads (`stark_quantum_pad`):** Place 2+ pads anywhere in your world; right-click any pad to beam instantaneously between locations in a 3D cyan quantum column.
- **Secret Endgame Boss: Infinite Ultron (*What If...?*):** 600-HP Six-Stone cosmic boss (`infinite_ultron_summon`) with golden-violet 3D armor and orbital cosmic beams, dropping the *Synthetic Infinity Power Cell* and unlocking the **Infinite Ultron** pre-made suit (19 total presets!).
- **Tactical Suit Profiles (`jarvis profile 1 / 2 / 3`):** Instant one-command preset switching between *Profile 1 (Assault Combat)*, *Profile 2 (Stealth Recon)*, and *Profile 3 (Supersonic Speed)*.

---

## [5.0.0] - 2026-12-26
### Added
- **Colossal Veronica Orbital Capital-Ship Satellite:** Upgraded Veronica in the sky to a massive 42-block white/slate/gold multi-deck orbital battleship carrier with armored hangar wings, elevated rear command bridge with cyan viewports, twin glowing ion thrusters, and underslung drop-pod bay.
- **Cinematic Helmet Visor Boot-Up Sequence:** Equipping a Modular Helmet plays a metallic faceplate slam-down shutter animation followed by a `STARK OS v5.0` holographic calibration overlay.
- **Giant Stark Industries Arc Reactor (`giant_arc_reactor`):** Custom 3D rotating main-plant reactor that wirelessly beams `+2,500 AE/s` to all players' personal Arc Reactors within 48 blocks.
- **Automated Stark Laser Defense Turret (`stark_defense_turret`):** Custom 3D rotating turret that automatically fires 3D cyan Repulsor beams at hostile mobs & bosses within 28 blocks.
- **Shareable Stark CAD Blueprint Disk (`suit_blueprint_disk`):** Save any custom suit's Alloy, Frame, RGB Paint & Name (`Shift + Right-Click`) and clone it onto another Modular Suit (`Right-Click`).
- **S.H.I.E.L.D. Bounty Mission Contracts (`shield_contract`) & Recruitable Allies (`jarvis war machine` / `jarvis rescue`):** Deploy rogue villain bounties for Nanotech stipends and summon autonomous War Machine or Rescue AI allies to join your squad.
- **Monumental Overworld Landmarks:** Naturally generating **Stark Tower Skyscrapers** (with roof Giant Arc Reactor & Defense Turrets) and floating **S.H.I.E.L.D. Sky-Helicarrier Flight Decks** at `Y = 142`.

---

## [4.3.0] - 2026-12-26
### Added
- **Massive Arsenal Expansion (+28 New Modular Upgrades — 101 Total Upgrades!):**
  - **16 New Suit Weapons (36 Total)** with 3D sculpted hotbar/inventory models, 3D combat visuals, continuous hold-to-fire support, and JEI/REI/EMI recipes: *Anti-Personnel Shoulder Darts*, *Heavy Acoustic Pulse Cannon*, *High-Voltage Arc Taser*, *Corrosive Nano-Acid Jet*, *Mark VII 6-Missile Swarm*, *Superheated Plasma Lance*, *Wakandan Kinetic Shockwave*, *Mark L Nanotech Battering Ram*, *Hard-Light Ramming Charge*, *Absolute Zero Cryo Nova*, *Quantum Dark-Matter Beam*, *Twin Stark Photon Cannon*, *Tactical EMP Warhead*, *Autonomous Hunter Nanites*, *Asgardian Uru Bifrost Beam*, and *Endgame Antimatter Annihilator*.
  - **6 New Weapon-Focused Reactor Mods (26 Total):** *Plasma Lens Focuser*, *Hyper-Rapid Weapon Cycler* (-25% cooldowns), *Liquid Nitrogen Coolant* (zero Supersonic thruster heat), *Gamma-Ray Power Cell*, *Asgardian Cosmic Conduit*, and *Synthetic Infinity Power Cell* (+800% energy, +75% weapon power).
  - **6 New Combat Tech Modules (39 Total):** *Shoulder Auto-Defense Turret*, *F.R.I.D.A.Y. Weak-Point Lock* (25% 1.75× crit), *Combat Siphon Nanites*, *Heavy Blast-Proof Lining* (100% explosion immunity), *Kinetic Feedback Loop*, and *Stark Omega Combat Matrix* (+50% power, -30% cooldowns).

---

## [4.2.0] - 2026-12-26
### Added
- **Next-Gen Aerodynamic Flight System:**
  - **Progressive Mach Ramp-Up & Sound Barrier Break:** Smooth acceleration curve in Fast & Supersonic flight; breaking **Mach 1.0** triggers a visible 3D sonic boom ring and thunderclap.
  - **Dynamic Turn-Banking Roll:** Your 3D suit physically leans and banks into left/right yaw turns during Fast and Supersonic flight.
  - **Emergency Air-Brake (`Sneak` while flying fast):** Flips your suit into an upright retro-thruster braking pose with forward palm blasts and rapid deceleration.
  - **Superhero 3-Point Landing:** Diving steeply into the ground unleashes a cinematic 3D shockwave that knocks back nearby enemies with zero fall damage.
  - **Thruster Heat Management:** Sustained Supersonic flight builds thruster heat (cooled in rain/water or immune with Promethium, Mysterium, or Hydro Thrusters).
- **Stark Suit Engineering System (`SuitEngineering`):**
  - Live **Power Load (`MW`) vs. Reactor Output Budget**, **Weight Class (`ULTRALIGHT` / `BALANCED` / `HEAVY` / `JUGGERNAUT`)** affecting flight agility, and **Combat Grade (`C` → `S+`)** displayed live inside the Stark Armor Station.
  - **6 Discoverable Engineering Synergies** with real combat & flight bonuses: *Arc Overload*, *Pyro-Vanguard*, *Unstoppable Juggernaut*, *Ghost Protocol* (2× cloak ambush crit), *Bleeding Edge* (faster cooldowns + blade lifesteal), and *Cosmic Godbuster*.

---

## [4.1.0] - 2026-12-26
### Added
- **Stark Instant Workshop Deployer Pod (`stark_workshop_pod`):** Auto-constructs a complete 9×9 Stark Industries Workshop with Armor Station, Fabrication Table, Holo-Table, Supercharger, 4 Armor Stands, and a formed Hall of Armor Gantry Pad.
- **Endgame Mark LXXXV Nano-Gauntlet (`nano_gauntlet`):** Ultimate Endgame artifact — right-click to trigger **"The Snap"** (spoken *"And I am Iron Man."* voice line + colossal golden-prismatic 3D shockwave dealing 150 cosmic damage to all hostiles in a 64-block radius).
- **Avengers-Style 3-Wave Boss Raid Events (`stark_threat_beacon` or `jarvis raid`):** Escalating 3-wave Marvel Villain invasion (Wave 1: Whiplash + Iron Monger, Wave 2: Crimson Dynamo + Titanium Man, Wave 3: Ultron Prime + The Mandarin) rewarding Uru, Nanotech, Omega Capacitor, and a Godbuster Capsule.
- **Selectable Suit AI Personalities (`jarvis switch friday / edith / ultron / jarvis`):** Each AI has its own spoken voice (female voice for F.R.I.D.A.Y. & E.D.I.T.H., deep voice for ULTRON) and passive bonus (*J.A.R.V.I.S.*: -15% energy cost, *F.R.I.D.A.Y.*: +15% weapon power, *E.D.I.T.H.*: +50% Orbital Scan & Strike boost, *ULTRON*: +30% Iron Legion Sentry damage).
- **Mark V Portable Briefcase (`suit_briefcase`):** Iron Man 2 pocket suit — `Shift + Right-Click` while wearing any custom suit to pack it inside, `Right-Click` anywhere to unfold and equip it.
- **Upper Stratosphere Zero-G Flight & Veronica Sky-Docking (`Y >= 240`):** Low-gravity high-altitude flight with spoken J.A.R.V.I.S. alert; sneak at `Y >= 250` while Veronica is in orbit to hot-swap your suit with Veronica's drop-pod suit mid-air and overcharge your reactor to 200%.

---

## [4.0.0] - 2026-12-26
### Added
- **Interactive J.A.R.V.I.S. Chat Voice Assistant:** Type commands in chat (`jarvis status`, `jarvis scan`, `jarvis hand`, `jarvis wingman`, `jarvis formation`, `jarvis house party`, `jarvis recall`, `jarvis normal/fast/supersonic`) — J.A.R.V.I.S. responds with **6 new spoken voice clips** (18 total) and executes the protocol live.
- **Real-Time Battle-Damage & Subsystem Diagnostics:** Individual armor pieces (Head, Torso/Arms, Legs, Boots) dynamically turn cyan/amber/flashing red on the Avengers HUD wireframe silhouette based on live durability, with 3D sparks & smoke trailing from damaged suits and J.A.R.V.I.S. voice warnings on heavy hits.
- **Veronica Orbital Deep-Scanner (`jarvis scan` or Stark Holo-Table):** Sweeps a 3D cyan radar dome across the terrain and projects 15-second glowing 3D wireframe cubes highlighting Palladium/Vibranium ore clusters (cyan) and Stark/Villain structures (gold).
- **Veronica Mid-Combat "Give Me a Hand" Emergency Pod (`Shift + X` or `jarvis hand`):** Slams an orbital replacement pod onto your position, blasting enemies away, fully repairing all 4 armor pieces to 100%, healing +6 hearts, and overcharging your personal Arc Reactor to 200%.
- **Stark Hologram Command Table (`stark_holo_table`):** Projects a floating, rotating 3D holographic tactical map above the table; right-click for Orbital Scan & live tactical telemetry, `Shift + Right-click` to cycle Iron Legion formations.
- **Iron Legion Tactical Flight Formations (`jarvis formation`):** Switch deployed House Party Sentries between **V-Formation Escort**, **Perimeter Guard**, and **Hunter-Killer**.
- **Autonomous Wingman Suit (`Shift + C` or `jarvis wingman`):** Detach your worn custom suit as an airborne AI wingman that flies in formation, shoots targets, catches you if you fall, and re-equips on command.

---

## [3.6.0] - 2026-12-26
### Added
- **3 Flight Modes with Distinct 3D Animations (`Z` Key):**
  - **Normal (Hover):** Upright classic repulsor-stabilizer hover pose with compact thruster plumes.
  - **Fast (Jet Cruise):** Swept-back 45° forward-leaning jet pose, flared back wings, and high-speed directional thrust.
  - **Supersonic (Mach 2+):** Streamlined horizontal bullet-rocket dive pose (right fist forward, left arm tucked tight), maximum wing flare, blazing Mach afterburners, and continuous 3D sonic boom vapor cones.
- **Avengers (2012) Mark VII J.A.R.V.I.S. Helmet HUD:**
  - Far-left vertical `TAS / MSL` speed & altitude tape with live Mach tag and boxed altitude readout.
  - Bottom-left weapon banks with active selection & per-weapon cooldown bars.
  - Center curved semi-circular pitch gauge, heading compass, and rotating red-and-cyan target lock ring with enemy telemetry.
  - Right-side radial **SUIT DIAGNOSTICS** cluster featuring a live color-coded wireframe Iron Man suit silhouette, `RT PWR` gauge, knots readout, and `FLIGHT MODE [Z]` panel.
  - Bottom-right 4 circular system status badges (`FLT`, `SHD`, `CLK`, `DST`).
- **Spoken J.A.R.V.I.S. AI Voice System (`JarvisVoiceManager`):** 12 real spoken J.A.R.V.I.S. voice lines bundled directly in the mod, speaking automatically on suit startup, flight mode changes, target lock, low reactor power, suit ultimate, auto-rescue, and nanotech housing transforms.

---

## [3.5.0] - 2026-12-26
### Added
- **3D Sculpted Weapons in Hotbar, Inventory & In-Hand:** Custom multi-element 3D JSON models with isometric GUI and hand display transforms for all 20 Weapon Modules, Whiplash's Arc Plasma Whip, and The Mandarin's Ten Rings.
- **Continuous Hold-to-Fire Weapons:** Holding `F` fires sustained continuous streams with continuous Arc Energy drain for Chest Unibeam, Wrist Laser, Cryo-Freeze Beam, Flamethrower, Shoulder Minigun, Arc Whip, Gravity Beam, Gamma Unibeam, and Proton Cannon.
- **3D Weapon Deployment Animations:** Armor-mounted weapons smoothly slide, unfold, and extend out of the suit before/during firing and retract afterward.
- **Custom Per-Weapon Sound Profiles:** Dedicated multi-layered sci-fi sound effects for all 20 suit weapons.
- **MCU Movie Hologram UI Overhaul:** Upgraded Stark Armor Station, Stark Fabrication Table, and Hall of Armor Gantry screens to translucent cyan holographic glass with outer projection halos and animated scanning beams.
- **Upgraded 3D Multiblock Blueprint Hologram + Jade/WTHIT-Style Hover HUD:** Full 3D wireframe ghost block cubes with crosshair highlighting and a top-center Jade-style tooltip showing the exact required block icon, block name, placement status, and mod tag.

---

## [3.4.0] - 2026-12-26
### Changed
- **Complete 64×64 HD Icon Overhaul:** Regenerated all 105 item icons across the entire mod with metallic bevels, radial plasma glows, and distinct custom silhouettes (5 Arc Reactors, 4 Modular Armor pieces + overlays, 20 Reactor Mod Chips, 20 Weapon Modules, 33 Tech Modules, ingots, ores, capsules, and 6 Villain Boss Medallions).

---

## [3.3.0] - 2026-12-26
### Added
- **Direct Arc Reactor Nanotech Transformation (Mark L / LXXXV & Endo-Sym):** Press `H` while wearing a Nanotech, Endo-Sym, or Mysterium suit to retract/materialize the full 4-piece armor directly into/out of your personal Arc Reactor housing anywhere in the world.
- **Visible 3D Armor-Mounted Weapons:** Live 3D Shoulder Proton Cannon, extending Nanotech Energy Blade, 10 orbiting Golden Makluan Rings, Whiplash Arc Whip emitters, and Wrist Flamethrower on the suit mesh; 3D chest core syncs with personal Arc Reactor tier & glow.
- **Suit Mastery / Combat XP Leveling (`Mk.I` → `Mk.X`):** Suits earn Combat XP from firing weapons, gaining up to `+36%` weapon power and `-27%` energy cost at `Mk.X`, displayed on the J.A.R.V.I.S. HUD.
- **6 New Iconic Movie & Comic Pre-Made Suits (18 Total):** Mark XLII (Prodigal Son), Model 37 (Bleeding Edge), Model 51 (Model-Prime), Thorbuster Armor, Model 63 (Godbuster), and Mark XLIX (Rescue), plus paginated `SUITS` tab in the Stark Armor Station.
- **Natural Villain Bases:** Overworld generation for A.I.M./Whiplash Tech Bunker, Ten Rings Ancient Temple, and Ultron Vibranium Foundry with boss guardians.
- **Stark Arc Supercharger Block:** Instantly supercharges your personal Arc Reactor to 150% capacity with a 3D lightning tether.

---

## [3.2.0] - 2026-12-26
### Added
- **4 New Suit Alloys (10 Total):** Adamantium-Titanium Composite, Promethium-X Alloy, Endo-Sym Liquid Smart-Metal, and Mysterium Cosmic Alloy.
- **6 New Reactor Upgrade Mods (20 Total) & 6 Mod Slots per Reactor:** Quantum Void Siphon, Triple-Core Overdrive, Pyro-Thermal Harvester, Bio-Sync Life Regulator, Graviton Flight Stabilizer, and Omega Stark Capacitor.
- **6 New Suit Weapons (20 Total):** Mark I Wrist Flamethrower, Tri-Beam Repulsor Scatter, Jericho Micro-Cluster, Graviton Tractor Cannon, Gamma-Charged Hyper Unibeam, and Shoulder Proton Cannon (all with 3D effects & Weapon Wheel support).
- **12 New Suit Tech Modules (33 Total):** Supersonic Jet Boost, Hydraulic Repulsor Gauntlets, Industrial Excavation Servos, Stark Nutrient Synthesizer, Thermal Magma Seal, Tactical Sonar Scanner, Static Tesla Aura, Shockwave Stomp Boots, Hyper-Nano Mesh Mk.II, Quantum Phase Blink, Phoenix Revive Protocol, and Godbuster Cosmic Overclock.
- **Paginated Stark Armor Station:** Added `< PREV` / `NEXT >` navigation to `WEAPONS` and `TECH` tabs.

---

## [3.1.0] - 2026-12-26
### Added
- **Per-Player Personal Arc Reactors (`PlayerReactorManager`):** Each player owns a persistent implanted Arc Reactor (UUID-keyed, synced to client) that recharges passively even without armor and powers any suit worn. Right-click an Arc Reactor or use `IMPLANT -> PLAYER` in the Stark Armor Station to implant/swap.
- **8 Defense & Shield Mods:** 4 Reactor Mods (Aegis Hard-Light Shield Matrix, Titanium-X Protection Core, Concussive Blast Dampener, Nanotech Auto-Barrier Core) and 4 Suit Tech Modules (Reinforced Titanium Plating, Reactive Energy Shielding, Repulsor Projectile Deflector, Aegis Omni-Shield).

---

## [3.0.0] - 2026-12-26
### Added
- **3D Multiblock Blueprint Ghost Preview:** Clicking incomplete multiblock controllers projects a 3D guide.
- **Iron Man Story Advancements Tree:** 7 Survival progression Advancements under the `IronCraft: Stark Industries` tab.
- **First-Person Mach Speedlines:** Dynamic supersonic speedlines on the J.A.R.V.I.S. HUD while sprint-flying.
- **Auto-Rescue & Ally Protection Protocol (`Sneak + H`):** Freefall auto-equips your nearest custom suit from a Stark Armor Stand; `Sneak + H` sends a custom suit Sentry to guard an ally.
- **4 New Marvel Bosses (6 Total):** Whiplash (Ivan Vanko), Crimson Dynamo, Titanium Man, and The Mandarin with custom drops (Arc Plasma Whip, Ten Rings, Titanium-X Plating).
- **Natural Stark Industries World Structures (3 Rarities) + 4 Custom Architecture Blocks:** Common Supply Outpost, Rare Research Lab, and Legendary Orbital Vault built from Stark Wall Panel, Floor Tile, Reinforced Glass, and LED Light Panel.

---

## [2.2.0] - 2026-12-26
### Added
- **6 Custom Multiblock Structural Blocks:** Launch Deck Plating, Orbital Exhaust Blast Vent, Superconducting Accelerator Coil, Stark Prism Emitter Node, Stark Titanium Floor Panel, and Robotic Gantry Servo Base required to assemble each multiblock machine.

---

## [2.1.0] - 2026-12-26
### Added
- **Transforming 3D Multiblock Machines:** Veronica Orbital Launch Pad, Particle Accelerator, and Hall of Armor Gantry transform into custom 3D rendered machines when assembled.
- **Persistent Veronica Orbital Satellite:** Must be launched from the Veronica Launch Pad; visibly orbits in the sky and drops loaded custom/Hulkbuster suits on beacon call.
- **Upgraded House Party Protocol:** Expanded 128m / 256m range, per-suit checkbox selection, and Recall All Sentries.

---

## [2.0.0] - 2026-12-26
### Added
- **Survival Progression & World Gen:** Palladium Ore, Deepslate Palladium Ore, Vibranium Ore, Palladium Toxicity + Chlorophyll Detox Elixir, and Particle Accelerator New Element synthesis.
- **Boss Battles:** Iron Monger (Obadiah Stane) and Ultron Prime bosses with 3D `IronSuitMesh` models and Boss Bars.
- **Suit Ultimates (`X`) & Mid-Air Suit Summon (`H`).**
- **Full JEI / REI / EMI Recipe Integration.**

---

## [1.5.0] - 2026-12-26
### Added
- **Stark Fabrication Table:** Dedicated crafting station for all reactors, mods, modules, alloys, and armor pieces.
- **Realistic Multi-Stage 3D Explosions:** Flash, Mach shockwave rings, rising fireballs, shrapnel arcs, and smoke plumes.

---

## [1.4.0] - 2026-12-26
### Added
- **Per-Weapon Cooldowns** with live HUD countdowns.
- **MCU Curved-Visor J.A.R.V.I.S. HUD** and **Spider-Man/MCU Rotating Radial Weapon Wheel (`R`)**.
- **Physical 3D Flying Homing Rockets** (replacing beam rockets).

---

## [1.3.0] - 2026-12-26
### Added
- **Directional Stark Armor Stands** with full 3D `IronSuitMesh` armor display and 50-block Hall of Armor linking UI.
- **Bold Custom 3D Sculpted Iron Man Armor Models** with tapered chestplates, pauldrons, and emissive cores.

---

## [1.2.0] - 2026-12-26
### Added
- **Giant Hulkbuster & Heavy Mech Frame Scaling** (create custom giant armors).
- **Flight Pose Animation** and **Toggleable Terrain Block Destruction (`B`)**.
- **Avengers-Style Robotic Gantry Equip/Unequip Animation** and **Full Custom RGB Paint Mixer**.

---

## [1.1.0] - 2026-12-26
### Added
- Modernized **Stark Armor Station UI**, custom **3D Attacks**, **J.A.R.V.I.S. HUD**, and **Custom Layered Sci-Fi Sounds**.

---

## [1.0.0] - 2026-12-26
### Added
- Initial release of **IronCraft** for **Minecraft 1.21.11 (Fabric)** by **Pachecows**: 5 Arc Reactor tiers, modular armor system, pre-made movie/comic suits, weapons, flight, and Stark Armor Station.
