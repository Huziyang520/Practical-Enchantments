### 2.15.0 (2026-12-31)

- New optional crossover with Sophisticated Backpacks: Fletching Table Upgrade. Installed in a backpack, its settings tab opens a fletching table interface with three ingredient slots and one output slot, using the same recipes as a fletching table. Crafted from a fletching table, an upgrade base, two flint and a feather. Only available when Sophisticated Backpacks is installed.
- Thunder Alloy: 4 copper ingots and 4 gold ingots now make 8 thunder alloy ingots instead of 1.
- Thunder Alloy now carries the usual common tags (ingots, nuggets and storage blocks), works as a beacon payment item and as a beacon base block, and the cut stairs and slab are tagged as stairs and slabs.
- New enchantment: Propulsion (nautilus armor, single level). Increases the nautilus's swim speed by 20% and doubles its charged dash speed (up to 48 m/s from 24 m/s). Found in loot and from librarian trades. Both speed bonuses are configurable in Practical Enchantments' settings.
- Nautilus armor can now be enchanted.

### 2.14.0 (2026-12-30)

- New material: Thunder Alloy. 4 copper ingots and 4 gold ingots make a thunder alloy ingot; 9 nuggets make an ingot and 9 ingots make a block. The block has cut block, stairs and slab variants, which also come from the stonecutter (1 cut block, 1 cut stairs or 2 cut slabs per block).
- New item: Thunder Arrow. Calls down lightning where it hits. Crafted at a fletching table from a thunder alloy nugget, an arrow and a slime droplet.
- Explosive, teleport and thunder arrows now use their own projectile textures.
- Fletching table: the explosive arrow recipe order was adjusted.
- JEI: potion arrow recipes now show the potion and tipped arrow as cycling slots instead of one entry per potion.

### 2.13.0 (2026-12-29)

- Creative tabs: the main Practical Enchantments tab now uses the Evolution Enchanting Table as its icon, and a new "Practical Enchantments: Enchanted Books" tab holds one max-level enchanted book for every enchantment in this mod, with an evolved enchanted book as its icon.
- Evolved enchantments now draw a flowing multi-colour glint painted across the item like their animated name gradient. Its on/off switch, colours, cycle speed, strength, saturation and brightness are configurable in Practical Enchantments' settings under Visuals.
- Activation Core can now be fed to a tamed wolf: it raises the wolf's max health by 20 and heals 20, up to a 100 max health cap; nothing is consumed once the cap is reached.
- New enchantment: Feedback (wolf armor, single level). When the wolf wearing it heals, its owner heals half that amount, up to 10 health per heal. Found in loot and from librarian trades.
- Requires MerlinLib 1.5.3.

### 2.12.0 (2026-12-28)

- New item: Teleport Arrow. It teleports its shooter to where it lands — or, when it hits a creature, to that creature's position — with the ender pearl sound and particles. Crafted at a fletching table from an ender fragment, an arrow and a slime droplet.
- New block: Sturdy Anvil. Works like an anvil but never wears out and has no damaged form. Made in a smithing table from an anvil and a netherite ingot, no smithing template needed. Needs a diamond pickaxe or better to mine. Its dark netherite look sets it apart from an anvil, it counts as an anvil in recipes that take one, and with KeenLib installed it also runs anvil-smashing recipes.
- New item: Ender Fragment. An ender pearl splits into 4 ender fragments at a crafting table; with KeenLib installed, a falling anvil turns one ender pearl into 8.
- New item: Slime Droplet. A slime ball splits into 4 slime droplets (4 droplets shape back into a slime ball); with KeenLib installed, a falling anvil turns a slime ball into 9 slime droplets and a slime block into 81.
- The join notice now announces the daily update plan.

### 2.11.0 (2026-12-27)

- Fletching Tables now open a crafting GUI with three ingredient slots and one output slot; recipes are data-driven and can be added with data packs, and are visible in JEI with click-to-fill transfer. Added recipes: 8 arrows from flint, a stick and a feather; 4 spectral arrows from glowstone dust and 2 arrows; any number of tipped arrows from the same number of arrows and a lingering potion; 1 explosive arrow from an arrow, gunpowder and paper.
- New item: Explosive Arrow. On impact it explodes with half the power of TNT; if fired from a bow enchanted with Flame, the explosion leaves fire.
- Added a configuration option to disable the Chain Jump sound effect.
- All configuration options are now editable from the main menu configuration screen; existing `practical_enchantments-synced.toml` settings are migrated once to `practical_enchantments-local.toml`.

### 2.10.0 (2026-12-26)

- New enchantment: Gaia (boots, single level, evolution table only). Standing on grass, moss and similar natural blocks restores half a hunger bar and half a saturation bar every 5 seconds; incoming damage is reduced by 20% and fall damage by 95%. On lethal damage the item carrying Gaia is destroyed and the player survives with the Totem of Undying effect. Requires MerlinLib 1.5.1.
- New evolution: a boots item carrying Feather Falling III or higher, 8 lapis lazuli and 6 seconds, 75% success (Feather Falling is not kept), 20% transmutation into Frost Walker or Soul Speed, 5% failure.
- Gaia conflicts with Feather Falling and with death-save enchantments.
- MerlinLib 1.5.1: evolution rules can restrict transmutation to a chosen set of enchantments.

### 2.9.0 (2026-12-25)

- New enchantment: Freyr (swords, single level, evolution only). While held in the main hand, the sword swings automatically as soon as the attack cooldown is full; aimed at an attackable target it attacks normally, otherwise it swings at nothing. Requires MerlinLib 1.5.0.
- New evolution: a book or sword carrying Frenzy, 64 emeralds and 24 seconds, 90% success. Frenzy is not kept on success.
- Frenzy now conflicts with Tolerance; Freyr conflicts with Tolerance. Existing items keep working.
- MerlinLib 1.5.0: enchantment acquisition blacklists for loot, trade, enchanting table and evolution, edited from MerlinLib's configuration screen (Disabled enchantments).
### 2.8.0 (2026-12-24)

- New enchantment: Tolerance (weapons, levels I–III). Attacks still land when the crosshair is slightly off the target; higher levels allow a wider deviation.
- New enchantment: Momentum (weapons, single level). Killing a full-health target with at least 20 max health, then killing another such target within 8 seconds without attacking in between, heals 0.4× the damage dealt and grants +100% damage for 8 seconds, stacking multiplicatively per trigger.
- Dimensional Extraction now conflicts with Incinerate.
- Dimensional Extraction drop chances now scale with Looting (+20% per level).

### 2.7.0 (2026-12-23)

- New enchantment: Butcher (swords, axes, spears, maces, single level). Deals more damage to animals (+50%, or +80% with an axe) and multiplies the meat they drop (×2, or ×3 with an axe).
- Dimensional Extraction drop rules now live in a data pack (`data/practical_enchantments/dimensional_extraction/`), so additional mobs and drops can be added without code.
- Dimensional Extraction drop chances are configurable per mob again.

### 2.6.0 (2026-12-22)

- Enchantment tooltips no longer get a description line from Practical Enchantments itself. The translation keys remain, so the Enchantment Descriptions mod still shows them when installed.
- Fixed Fabric config values not being applied when saved from the config screen; settings such as the Dimensional Extraction drop chances now take effect without a manually triggered reload.
- Illumination now conflicts with Bright. Its light no longer flickers.
- Torchbearer now also accepts redstone torches, consumes the torch on success in survival (creative stays vanilla), no longer swings the player's hand, and makes the arrow disappear after planting the torch.
- Fixed Arrowfall not triggering after a data pack or world reload; it now resolves its enchantment by id.
- Dimensional Extraction drop chances are now configurable per mob; Illumination has a light-level setting and Torchbearer a master switch.
- New enchantment: Dimensional Extraction (weapons). Killed villagers, pigs, chickens, sheep, withers, blazes, zombies, piglins, zombified piglins, wardens, drowned, iron golems, copper golems and snow golems can drop unusual loot, from crops and leather to a wither skeleton skull, a heart of the sea, a block of diamonds or an Activation Core. Found at the enchanting table, in loot and from librarian trades.
- New item: Activation Core, a dark material dropped by golems killed with Dimensional Extraction.
- New enchantment: Illumination (helmets and amulets). Wearing illuminated gear or an illuminated amulet, or holding an illuminated amulet, provides a dynamic light source. Found at the enchanting table, in loot and from librarian trades.
- New enchantment: Torchbearer (bows and crossbows). An arrow that hits the top or side of a block at a valid spot plants a torch (ordinary, soul or copper) from your inventory; with no torch nothing happens. Found in loot and from librarian trades.
- Evolved enchantments now have a coloured, animated enchantment glint in addition to their animated name gradient. The name gradient (on/off, colours, cycle speed, character spacing, saturation and brightness) and the animated glint (on/off, colours, cycle speed and brightness) are configurable in MerlinLib's client settings.
- New MerlinLib setting: recolour the vanilla enchantment glint for all foiled items. Off by default.

### 2.5.0 (2026-12-21)

- New enchantment: Chain Jump (boots, levels I–III). Jump again in mid-air, once more per level, each extra jump as high as a normal jump. Only the extra jumps show particles and play the firework rocket launch sound; the first, normal jump has none. Found at the enchanting table, in loot and from librarian trades.
- The netherite amulet now upgrades from a diamond amulet with a netherite scrap, matching the book bag.
- New advancements: Stone of Mysterious Power (obtain a block of amethyst), Power of Evolution (obtain an Evolution Enchanting Table, requires Stone of Mysterious Power) and Spirits of Nature (cut a plant from a Spirit Block with a stonecutter, requires Power of Evolution).
- Born Fearless now requires Power of Evolution first.

### 2.4.0 (2026-12-20)

- Sandevistan afterimages now hold for about 6 seconds at full opacity instead of fading; when the sprint ends they pause briefly, then vanish one by one, oldest first, with a small gap between each. Sandevistan no longer applies to amulets.
- Sandevistan held items now match the ghost body and armour: same colour, same unlit look, and no leftover enchantment glint.
- Sandevistan now plays a start sound when a sprint begins.
- Thor now evolves from a Sharpness V netherite axe (not any axe) or a Breach III+ mace; the JEI evolution screen shows those exact inputs.
- New enchantment: Animism (amulets). Breaking flowers, leaves, grass and other plants drops a Spirit Orb instead of the usual drops; Fortune increases the amount. Found in overworld chests and from librarian trades.
- New items: Spirit Orb and the Spirit Block building set (spirit block, stairs, slabs, walls, polished, bricks and chiseled). Use a Spirit Block in a stonecutter for saplings, leaves, seeds and plantable crops.
- Supports 26.4.x.

### 2.3.0 (2026-12-19)

- Sandevistan afterimages are paler: their colour saturation is now a setting (default 45%).
- Sandevistan afterimages now replay the renderer's layers, so armour, held items and equipped trinkets or backpacks are shown too.
- Sandevistan now tears at the screen once its sprint speed bonus passes the glitch line (100% by default): glitch blocks, tear bands and jagged lines flicker across the screen and get bigger and deeper as the bonus climbs towards the death line. The glitch line and its intensity are settings too.
- Sandevistan sprinting now grants Super Armor: while it is active, taking damage costs health and nothing else — no knockback, no hurt flash or sound, and no interrupted sprint.
- New hidden advancement: Born Fearless — reach a 200% Sandevistan sprint speed bonus.
- Advancement descriptions no longer end with a full stop, and the root advancement now uses the leather book bag icon.

### 2.2.0 (2026-12-18)

- New enchantment: Sandevistan (chestplates). Walking speed +20% and sprinting speed +60%, and sprinting keeps building speed: every 2.5 seconds the bonus grows by 10%, from 100% by 25% per 2 seconds plus 0.2 damage every tick, and at 300% you die. Sprinting lets you step up a full block, wears the chestplate down faster, and leaves fading, colour-shifting translucent afterimages of the player behind you.
- Sandevistan can only be evolved from a chestplate with Curse of Binding (32 lapis, 75% chance), and the curse is kept.
- New advancement: A Friend's Wine — hand another player a bottle of Dizziness potion.
- Zeus & Poseidon now trigger when a thrown trident strikes a creature directly, and the thunderstorm cooldown default is now 1200 seconds.

### 2.1.0 (2026-12-16)

- Two new enchantments: Isolation (melee and ranged weapons) and Thor (axes and maces).
- Isolation stops leader zombies from calling reinforcements and stops zombie piglins and piglins from spreading their anger to nearby kin.
- Thor prevents ignition, reduces fire damage and grants lightning immunity while held; critical hits call down lightning, with a chance of extra bolts around the target.
- Thor can be evolved from an axe or mace with Sharpness V or Breach III or higher, keeping the source enchantment.
- Evolution rules carry their own lapis cost, duration and chances, configurable per enchantment.

### 2.0.3 (2026-12-15)

- Every enchantment description now ends with a full stop.
### 2.0.2 (2026-12-11)

- Flight is a treasure find now: its book drops from End City and Bastion Remnant treasure chests.
- Amulets found in loot chests carry an enchantment again.
- Loot enchanted books can now hold every enchantment this mod lists as a loot find, so they also turn up in other mods' chests that roll random books.

### 2.0.1 (2026-12-11)

- Amulets found in loot chests carry an enchantment again.
- Loot enchanted books can now hold every enchantment this mod lists as a loot find, so they also turn up in other mods' chests that roll random books.

### 2.0.0 (2026-12-05)

- Requires MerlinLib 1.4.0 or newer.
- Shipped for 1.20.1 (Forge), 1.21.1 (NeoForge), 26.1 - 26.2 (NeoForge, Fabric) and 26.3 (NeoForge, Fabric).
- Thirteen new enchantments: Eye of Judgment, Verdict, Point Blank, Sniper, Arrowfall, Mutual Destruction, Wildfire, Benevolent Strike, Righteous Cleave, Intimidation, Lightning Rod, Scavenger and Disarm.
- Two new effects, each with its own potion: Panic (dropped items cannot be picked up) and Dizziness (left and right, forward and back are swapped, and sprinting is disabled).
- Flight: the previous "Chinese" enchantment now grants creative flight, and its in-game description says so.
- Gentle Descent and Undying Drop are no longer part of this mod.
- New advancements for the new enchantments and effects.
- The 26.1 - 26.2 and 1.21.1 lines are brought up to the 26.3 baseline, with each version using its own brewing, advancement and loot formats.
- Enchantment description lines are no longer duplicated when another enchantment-description mod is installed.

### 1.9.0 (2026-11-21)

- Requires MerlinLib 1.3.1 or newer.
- Shipped for 1.20.1 (Forge), 26.1 - 26.2 (NeoForge, Fabric) and 26.3 (NeoForge, Fabric).
- The book bag screen shows how many of its 27 slots are filled.
- The book bag and the evolution table draw the vanilla container backdrop again: the world behind them is dimmed, and hovering an item shows its tooltip.
- The book bag search box can be clicked and typed into.
- Enchantment names keep their flowing colour, and mods that look enchantment names up by their text - Enchantment Descriptions among them - find them every time instead of only intermittently.
- The evolution table spins the item it is working on, and its recipes appear in JEI and its contents in Jade.
- The iron, gold and diamond book bags use a cross-shaped recipe, and the netherite amulet is made on a smithing table.
- On 1.20.1 the settings screen is the NeoForge configuration screen (Neo Configuration Screen Port); Cloth Config is no longer used or required.
- On 26.1 - 26.2 the book bag, the evolution table and the enchantment colours open and behave as they do on 26.3.

### 1.8.1 (2026-11-12)

- Requires MerlinLib 1.1.0 or newer.
- Provocation, Invisible Air and Heavy Blow no longer replace the vanilla attack damage call, so they
  work alongside mods that hook the same call (Botania among them).
- Fixed the Repeating Crossbow charge time settings having no effect on 26.1 - 26.2.

### 1.8.0 (2026-11-07)

- Requires MerlinLib 1.1.0 or newer.
- Shipped for 1.20.1 (Forge), 1.21.1 (NeoForge), 26.1 - 26.2 (NeoForge, Fabric) and 26.3 (NeoForge, Fabric).
- Every enchantment parameter is now a setting: 117 of them, grouped as vanilla tweak toggles, armour,
  weapons, tools, effects and linked enchantments, and sorted by enchantment inside each group.
- Changing a value does not change any default: out of the box the mod behaves exactly as in 1.7.0.
- On NeoForge the settings use the loader's own configuration screen; with Cloth Config, Jupiter or
  MezzConfig installed the same settings can be edited from their screens on every loader.
- Settings that are needed while the game is still starting (bleed and rot layer timing, the wrath
  potion duration) are read from the config file before registration, so editing them takes effect on
  the next launch instead of the one after.
- Settings that the client also uses for prediction (Heavy Blow attack cooldown, Repeating Crossbow
  charge time, Swift Arrow speed, Invisible Air damage, Aerial Haste mining speed) must hold the same
  value on client and server; NeoForge syncs them, Fabric and Forge read the local file.

### 1.7.0 (2026-11-04)

- Requires MerlinLib 1.1.0 or newer.
- Shipped for 1.20.1 (Forge), 1.21.1 (NeoForge), 26.1 - 26.2 (NeoForge, Fabric) and 26.3 (NeoForge, Fabric).
- New enchantments: Swift Arrow, Trauma, Hide Skin, Repeating Crossbow and Hunting Arrow.
- New effects: Bleed (stacks up to 5, bursts on the fifth) and Rot (stacking damage that wears armour down).
- Powerful now knocks targets back and makes them bleed instead of adding damage. Its in-game description
  changed accordingly.
- Hide Skin keeps you off the powder-snow sinking and stops freezing damage while worn.
- Hunting Arrow turns your arrows into Twilight Forest seeker arrows.
- New toggles: Quick Charge on bows, Power on crossbows, Thorns on shields.
- Infinity now prefers spectral arrows over ordinary ones when both are in the inventory.
- Bright now consumes one durability every 27.5 seconds of night instead of 13.75.
- Ember Quench and Twilight Slayer now really come out of Twilight Forest chests.

### 1.6.1 (2026-10-28)

- Requires MerlinLib 1.0.0 or newer.
- Shipped for 1.20.1 (Forge), 1.21.1 (NeoForge), 26.1 - 26.2 (NeoForge, Fabric) and 26.3 (NeoForge, Fabric).
- Provocation and Heavy Blow are sold by librarians and can be found in chests again.
- Invisible Air is no longer unobtainable: mobs spawn holding a sword that carries it, and it drops with the sword.
- Beheading, Frenzy, Life Steal, Soul Siphon, Venom, Penetration, Smashing, Wither Aspect, Demonic Pact and
  Execution now really show up in the chests the lists always promised.
- Bright, Lumberjack, Powerful and Aerial Haste no longer come from the enchanting table, as designed.
- Swords, axes and spears can all carry the melee enchantments.

### 1.6.0 (2026-10-27)

- Requires MerlinLib 1.0.0 or newer.
- Shipped for 1.20.1 (Forge), 1.21.1 (NeoForge), 26.1 - 26.2 (NeoForge, Fabric) and 26.3 (NeoForge, Fabric).
- New enchantments: Provocation, Heavy Blow, Invisible Air and Obsidian Walker.
- New items: iron, golden, diamond and netherite amulets. Armour enchantments work while an amulet is worn
  in a trinket slot or held in the offhand, and upgrading an amulet keeps every enchantment on it.
- Flawed obsidian: left behind by Obsidian Walker, it cracks in three stages and melts back into lava, and
  mining it turns it into lava as well. It covers as wide an area as Frost Walker does.
- Wrath: a new potion, its splash, lingering and tipped-arrow forms, and the brewing chain that leads to it.
- The amulet price in an anvil stays low, so reinforcing one never runs into "Too Expensive".
- Settings can also be edited from MezzConfig when it is installed; it is not required.

### 1.5.0 (2026-10-23)

- Requires MerlinLib 0.9.1 or newer.
- Shipped for 1.20.1 (Forge), 1.21.1 (NeoForge), 26.1 - 26.2 (NeoForge, Fabric) and 26.3 (NeoForge, Fabric).
- Released under CC0-1.0.
- Incinerate: a mob killed by it leaves no loot behind and no longer splits.
- Twilight Slayer: the night bonus applies in every dimension again, not only in the Twilight Forest.
- Godwood Aura: doubled mob drops and a chance of an extra ambrosium shard when breaking blocks; it cannot sit next to Incinerate or Looting.
- Four enchantments for the Twilight Forest and the Aether, registered only when their mod is installed.
- The vanilla enchantment adjustments can be switched on and off from the server configuration.

### 1.4.0 (2026-10-21)

- Requires MerlinLib 0.9.0 or newer.
- Shipped for 1.20.1 (Forge), 1.21.1 (NeoForge), 26.1 - 26.2 (NeoForge, Fabric) and 26.3 (NeoForge, Fabric).
- Bright: at night a helmet now loses one durability every 13.75 seconds instead of every second, so it lasts a night.
- Chinese: taking the chestplate off in creative mode no longer takes the flight away.

### 1.3.2 (2026-10-04)

- Requires MerlinLib 0.8.5 or newer.
- The join notice is now sent through MerlinLib's notice feature, so it follows that mod's master switch and per mod switches instead of a switch of its own.
- Exclusive set tags are written as separate members, which restores the mutual exclusion between the affected enchantments.
