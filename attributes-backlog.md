## Attributes

### Puffish Attributes
- [x] **Max Health** – Increases total health pool.
- [ ] **Damage Resistance** – Reduces all incoming damage by a flat percentage.
  - Called "Resistance"
  - [ ] Implement a cap to damage resistance
- [x] **Health Regeneration** – Flat regeneration per second or based on max HP.
- [x] **Healing Received** – Increases all healing effects applied to you.
- [ ] **Stamina** – Resource used for blocks, dashes, and shield abilities.
  - [ ] Integrate with Epic Fight's stamina

- [x] **Ranged Damage** – Bows and ranged attacks deal less damage.

- [x] **Life Steal** – Recovers a portion of health based on damage dealt.
- [x] **Knockback Power** – Increases knockback distance on melee hits.
  - Called "Knockback"
- [x] **Armor Penetration** – Reduces effectiveness of enemy armor against your attacks.
  - Comes in two versions "Armor Shred" and "Toughness Shred"
- [x] **Melee Damage** – Increases all physical melee attack damage.
- [x] **Attack Speed** – Boosts speed of weapon swings or combos.


### Iron's Spells N Spellbooks
- [x] **Spell Power** – Reduces effectiveness of offensive magic (low casting damage).
- [x] **Cast Speed** – Slower casting time if they do use spells (clunky magic use).
- [x] **Mana Regeneration** – Passive mana gain is lower (less sustained casting).
- [x] **Cooldown Reduction** – Reduces cooldowns of healing or support spells.
  - More like "Spell Cooldown Reduction"
- [x] **Max Mana** – Expands total mana pool to support frequent spell usage.

- [ ] **Aura Spells** - Spells with effects centered on the caster
  - Probably can scale distance with spell power

- [ ] **Spell Range** - Increases spell ranges
  - Sounds like a pain in the ass to implement, but...

### Epic Fight
- [ ] **Bloodlust** – Temporary buffs when slaying enemies (e.g., speed, regen, attack power).
  - Check this, I think it is a skill
- [ ] **Parry Window** – Increases timing window to successfully parry attacks.
  - Must be a skill
- [ ] **Kiting Control** – Slows or roots enemies on hit to keep distance.
  - Sounds like a good skill
- [ ] **Mark Target Range** – Allows you to designate enemy targets from farther away.
  - Mark target in general should be a skill. Useful for archers, rogues and summoners
- [ ] **Weight** - This attribute shortens the stun time when hit, but increases the stamina consumption of skills and decreases attack speed. Items with high attack speed will be affected more.
  - Make it be a debuff to stealth
- [ ] **Hide** - Skill that temporarily increases stealth attribute OR decreases AI chance of detection.
  - Probably some level of PVP invisibility unless specifically within some FOV

### OA
- [x] **Retaliation Damage** – Returns a portion of melee damage back to attackers.
  - Called "Thorns"
- [ ] **Damage Absorption** - Absorbs a percentage of received damage from close allies
  - Split this into:
  - [ ] **Protection Radius** – Radius in which nearby allies benefit from your damage resistance aura.
    - Called "Damage Absorption Radius"
  - [ ] **Protective Aura Strength** – Scales how much damage you absorb from allies.
    - Called "Damage Absorption Strength"
- [ ] **Stamina Regeneration** – Rate of stamina recovery over time.
- [ ] **Threat Generation** – Increases aggro generation; enemies focus more on you.
  - Not necessarily a taunt. It just nudges enemy AI to target you. A taunt would **make** them change target.
- [ ] **Crowd Control Resistance** – Reduces duration/effect of slows, roots, stuns, etc.
  - Let's call it "Tenacity"

- [ ] **Critical Hit Chance** – Reduced chance to land critical strikes.
- [ ] **Move Speed** – Slightly slower movement speed due to heavy armor or bulk.
  - Not to be confused with Sprinting Speed
- [ ] **Offensive/Defensive/Support/Escape Cooldown Reduction** – Longer cooldowns on burst or offensive abilities.
  - Reduce (or, well, increase) cooldown reduction based on type of ability
  - Will required some categorizing of all shit between the other 3 mods

- [ ] **Critical Heal Chance** – Chance for healing spells to restore more than expected.
- [ ] **Ally Vision** – Reveals ally health bars and statuses within a wide radius.
- [ ] **Support/Offensive/Defensive/Escape Spell Power** – Increases effectiveness of buffs, barriers, or cleansing.
  - Will required some categorizing of all shit between the other 3 mods

- [ ] **Block Efficiency** – Weaker when using shields or blocking mechanics.

- [ ] **Multi-Cast Chance** – Chance to cast a spell twice in rapid succession.
- [ ] **Spell Critical Chance** – Chance for spells to deal bonus (critical) damage.
- [ ] **Area of Effect Radius** – Expands the effective range of area-based spells.
- [ ] **Control Potency** – Enhances strength and duration of slows, stuns, or roots from spells.
- [ ] **Ward Power** – Increases strength or durability of magical shields/barriers.
- [ ] **Spell Penetration** – Ignores a portion of target's resistances or armor.

- [ ] **Projectile Speed** – Poor performance with ranged weapons.
  - A positive version would be faster projectiles (so they would reach farther/fall less)
- [ ] **Critical Damage Multiplier** – Boosts how much extra damage critical hits deal.
- [ ] **Rage Generation** – Builds up rage when taking or dealing damage.
  - Acts like another resource bar.
  - Maybe put it above hunger. Hunger could be frozen as one enters rage, btw (since regeneration would now come from rage).
- [ ] **Rage Power** – Increases the bonus damage, lifesteal, or resistance granted while enraged.
- [ ] **Unstoppable Duration** – Extends the time during which you ignore crowd control or status effects.
- [ ] **Berserk Threshold** – Enables rage state below a certain health percentage.

- [ ] **Casting Stability** – Easily interrupted if trying to channel or use abilities outside their niche.

- [ ] **Combo Power** – Boosts effectiveness of chained melee attacks.
  - I think this is an epic fight skill
- [ ] **Skill Cooldown Reduction** – Shortens cooldowns on combat techniques.
  - Plug in epic fight
- [ ] **Execution Damage** – Deals bonus damage to low-health enemies.

- [ ] **Backstab Bonus** – Extra damage when attacking from behind or while undetected.
  - Somehow show the rogue he is hidden (plug into stealth, probably)
- [ ] **Disarm Chance** – Chance to disable or interrupt enemy abilities briefly.
- [ ] **Bleed Effectiveness** – Increases the duration or damage of bleeding effects.
- [ ] **Poison Power** – Enhances damage-over-time effects from poisons or toxins.

- [ ] **Headshot Bonus** – Increases damage when hitting enemies in weak spots.
  - Will probably require a datapack to determine "weak spots". (Always default to head and groin)
- [ ] **Draw Speed** – Reduces time to draw bows or ready ranged attacks.
- [ ] **Tracking Vision** – Highlights targets hit or detected within line of sight.
  - Tricky... But good.

- [ ] **Summon Beast Power** – Enhances stats of animal or plant-based summoned creatures.
- [ ] **Biome Affinity** – Grants stat bonuses when in specific biomes or near plants and stuff.
- [ ] **Weather Attunement** – Grants buffs or ability boosts depending on weather (e.g. rain = healing boost).
- [ ] **Animal Bond Strength** – Improves control and synergy with tamed or summoned beasts.

- [ ] **Summon Limit** – Increases the maximum number of creatures or entities you can summon at once.
- [ ] **Summon Power** – Boosts the damage or effectiveness of your summoned units.
- [ ] **Summon Health Bonus** – Increases the HP of summoned creatures.
- [ ] **Summon Duration** – Extends how long temporary summons stay active.
- [ ] **Summon Cooldown Reduction** – Reduces cooldown between summon casts.
- [ ] **Command Radius** – Expands the range at which you can direct or reposition minions.
- [ ] **Summon Speed** – Increases movement and attack speed of summoned units.

- [ ] **Armor Bonus** – Light armor scaling; depends on summons for protection.
  - Maybe call "Armor Efficiency", then we could increase it for some folks too.
  - Maybe tank x barbarian is the difference between armor efficiency and lifesteal.
  - Minecraft DO have armors, and tanks should need to use them. Barbarians using armor should be a detriment.
  - So tanks have more Armor Efficiency and some resistance.
  - Barbarians have life steal (and rage scaling) and some resistance.
- [ ] **Strength** - Better handle armor with more weight


- [ ] **Stealth Effectiveness** – Reduces enemy detection range and improves invisibility spells or passives (also reduces sound produced).
  - Some version of this exists as "Stealth" in puffish's
  - Make it work with spells and skills.

## Backlog

### 🧿 Summoner Archetype – Attribute List

#### ✅ Primary Attributes (Enhanced by the archetype)

- **Resummon Efficiency** – Reduces cost (mana, stamina, etc.) to replace lost summons.
- **Minion Loyalty** – Reduces chance of summon disobedience or wandering AI.
- **Link Health** – Allows you to sacrifice your health to heal or shield your summons.
- **Summon Burst** – On summon, causes small AoE effects (damage, slow, stun).
- **Tether Strength** – Improves range/duration of abilities that link you to your summons.
- **Soul Harvest** – Restores resources when your summons kill enemies.

#### ❌ Penalized Attributes (Weakened to reinforce the niche)

- **Direct Damage** – You deal significantly less damage with your own attacks or spells.
- **Attack Speed** – Personal combat actions are sluggish or weak.
- **Melee Damage** – Very poor performance in close combat.
- **Block Efficiency** – Weak at defending yourself with shields or blocks.
- **Threat Control** – Cannot easily draw aggro to yourself or redirect enemy focus.
- **Crowd Control Resistance** – Easily interrupted or stunned while casting or controlling summons.
- **Armor Bonus** – Light armor scaling; depends on summons for protection.
- **Movement Speed** – Slightly reduced due to spellcasting focus.
- **Spell Critical Chance** – Summoner spells prioritize utility over raw burst.
- **Projectile Accuracy** – Weak with physical ranged weapons.

---

### 🌿 Druid Archetype – Attribute List

#### ✅ Primary Attributes (Enhanced by the archetype)

- **Nature Power** – Boosts the effectiveness of nature-based spells (roots, vines, poison, growth).
- **Regeneration Power** – Increases healing-over-time strength for self and allies.
- **Shapeshift Efficiency** – Reduces cost and increases duration of shapeshift forms.
- **Aura of Life Strength** – Boosts passive healing auras around the druid.
- **Poison Potency** – Increases the damage and duration of natural poisons.
- **Thorns Effectiveness** – Reflects more damage when hit by enemies.
- **Photosynthesis** – Restores mana or health while standing in sunlight.
- **Cleanse Power** – Boosts effectiveness of removing poison or negative effects.
- **Earth Resistance** – Reduces damage taken from nature-based or physical terrain effects.
- **Plant Growth Speed** – Increases rate of druidic plant growth or terrain alteration.
- **Elemental Shift Cooldown** – Reduces cooldown of elemental form changes.
- **Mana Regeneration** – Supports long-term casting of natural spells.

#### ❌ Penalized Attributes (Weakened to reinforce the niche)

- **Spell Critical Chance** – Nature spells are stable but rarely “crit”.
- **Attack Speed** – Slower with physical weapons in human form.
- **Melee Damage** – Weaker outside of beast form.
- **Armor Bonus** – Limited armor use; prefers robes or natural gear.
- **Block Efficiency** – Does not perform well with shields or physical defense.
- **Threat Generation** – Can’t easily draw aggro or tank.
- **Cooldown Reduction** – Long cooldowns on shapeshifting or powerful abilities.
- **Projectile Speed** – Ineffective with bows or ranged physical attacks.
- **Weapon Mastery** – Weak synergy with traditional melee or ranged weapons.
- **Casting Stability** – More vulnerable to interruptions during channeling or long spells.


---

### 🏹 Archer Archetype – Attribute List

#### ✅ Primary Attributes (Enhanced by the archetype)

- **Ranged Damage** – Increases damage dealt with bows, crossbows, or thrown weapons.
- **Projectile Speed** – Makes arrows and other projectiles fly faster.
- **Projectile Accuracy** – Reduces inaccuracy or spread; improves hit consistency.
- **Critical Hit Chance** – Higher chance for ranged attacks to crit.
- **Critical Damage Multiplier** – Boosts the bonus damage on critical ranged hits.
- **Movement Speed** – Enhances mobility for kiting and repositioning.
- **Ammo Efficiency** – Chance to not consume arrows or regenerate ammo over time.
- **Stamina** – Used for mobility and evasive maneuvers.
- **Stamina Regeneration** – Allows quick recovery after dodges or sprints.
- **Evasion** – Flat chance to avoid incoming attacks while moving.
- **Range Mastery** – Increases max effective attack range.

#### ❌ Penalized Attributes (Weakened to reinforce the niche)

- **Melee Damage** – Reduced effectiveness in close-quarters combat.
- **Max Health** – Lower health pool; relies on distance rather than tankiness.
- **Armor Bonus** – Weaker armor scaling; vulnerable to direct damage.
- **Block Efficiency** – Poor at blocking or using shields.
- **Crowd Control Resistance** – Can be locked down if caught.
- **Threat Management** – Less capable of pulling aggro or defending allies.
- **Summon Limit** – Typically doesn’t work with companions or pets.
- **Healing Power** – Limited support or recovery capabilities.
- **Spell Power** – Very low or no access to magic-based abilities.
- **Protective Aura Strength** – No defensive or support auras for allies.


---

### 🗡️ Rogue Archetype – Attribute List

#### ✅ Primary Attributes (Enhanced by the archetype)

- **Critical Hit Chance** – Significantly increased chance to land critical strikes.
- **Critical Damage Multiplier** – Boosts how much damage critical hits deal.
- **Movement Speed** – Higher base speed for repositioning and kiting.
- **Dodge Chance** – Chance to completely avoid incoming attacks.
- **Stamina** – Allows frequent dodging, dashing, or skill use.
- **Stamina Regeneration** – Speeds up recovery between evasive actions.
- **Initiative** – Increases damage or effects during the first few seconds of combat.
- **Combo Chain Efficiency** – Boosts multi-hit attack sequences.
- **Trap Mastery** – Boosts damage or reliability of traps and ambush tools.

#### ❌ Penalized Attributes (Weakened to reinforce the niche)

- **Max Health** – Lower health pool makes rogues vulnerable to mistakes.
- **Armor Bonus** – Limited armor scaling; relies on dodging rather than soaking damage.
- **Block Efficiency** – Weak with shields or blocking mechanics.
- **Threat Generation** – Difficult to hold aggro or keep enemy focus.
- **Healing Power** – Poor capacity to heal or support others.
- **AoE Radius** – Weak at fighting multiple enemies at once.
- **Spell Power** – Minimal effectiveness with magical damage or effects.
- **Summon Limit** – Rarely uses summons; lone wolf archetype.
- **Crowd Control Resistance** – Vulnerable to stuns and roots if caught.
- **Protective Aura Strength** – Lacks group defense or damage redirection.

--- 

### ⚔️ Fighter/Warrior Archetype – Attribute List

#### ✅ Primary Attributes (Enhanced by the archetype)

- **Weapon Mastery** – Increases damage and combo effects when using melee weapons.
- **Attack Speed** – Faster swings with swords, axes, spears, etc.
- **Stamina** – Large stamina pool for executing combos and martial skills.
- **Stamina Regeneration** – Allows quick recovery between bursts of action.
- **Critical Hit Chance** – Moderate chance to land critical melee strikes.
- **Block Efficiency** – Reduces stamina cost when blocking with a weapon.
- **Knockback Resistance** – Keeps footing in battle; less recoil from hits.
- **Melee Accuracy** – Reduces miss chance or misalignment in fast-paced melee.
- **Armor Bonus** – Solid base armor value without needing to be fully tanked.
- **Threat Balance** – Generates balanced aggro for solo or frontline play.
- **Weapon Swap Speed** – Faster transition between weapons or combat stances.

#### ❌ Penalized Attributes (Weakened to reinforce the niche)

- **Spell Power** – Little to no scaling from magic abilities.
- **Max Mana** – Low mana pool; rarely uses spells.
- **Mana Regeneration** – Very slow or no passive mana gain.
- **Summon Limit** – Limited capacity for companion-based play.
- **Elemental Affinity** – No bonuses from fire, frost, arcane, etc.
- **Healing Power** – Poor effectiveness when trying to support/heal others.
- **Projectile Speed** – Mediocre performance with bows or wands.
- **AoE Radius** – Has less reach than casters or archers when it comes to crowd clearing.
- **Revive Range** – Can’t assist from afar or heal others in emergencies.
- **Spell Critical Chance** – No benefit from magical crit bonuses.

---

### 🪓 Barbarian/Berserker Archetype – Attribute List

#### ✅ Primary Attributes (Enhanced by the archetype)

- **Critical Hit Chance** – Increases chance for melee attacks to deal critical damage.
- **Stamina** – Larger stamina pool for dodges, attacks, and rage abilities.
- **Stamina Regeneration** – Fast recovery of stamina during combat.
- **Damage Cap Break** – Allows exceeding normal damage output limits under rage.

#### ❌ Penalized Attributes (Weakened to reinforce the niche)

- **Spell Power** – Significantly reduced magic damage output.
- **Mana Regeneration** – Poor regeneration rate; not viable for spellcasting.
- **Max Mana** – Minimal mana pool (or none at all).
- **Cooldown Reduction** – Rage skills are locked behind longer cooldowns to balance burst.
- **Healing Received** – Heals are less effective; must rely on self-regeneration or life steal.
- **Block Efficiency** – Very ineffective when blocking; prefers taking damage and hitting back.
- **Protection Radius** – Lacks defensive auras; doesn’t provide group protection.
- **Threat Control** – Can’t reliably hold aggro or taunt enemies.
- **Casting Stability** – Easily interrupted if trying to channel or use abilities outside their niche.

---

### 🪄 Wizard Archetype – Attribute List

#### ✅ Primary Attributes (Enhanced by the archetype)

- [ ] **Spell Power** – Increases damage dealt by offensive spells.
- [ ] **Cast Speed** – Reduces the time required to cast spells.
- [ ] **Max Mana** – Increases total mana pool for extended casting.
- [ ] **Mana Regeneration** – Accelerates mana recovery over time.
- [ ] **Elemental Affinity** – Boosts damage or reduces cost of specific element types (e.g., fire, lightning, ice).
- [ ] **Cooldown Reduction** – Reduces cooldowns on spells and magical abilities.
- [ ] **Arcane Mastery** – Reduces mana cost of spells across the board.
- [ ] **Projectile Speed** – Increases travel speed of spells that fire projectiles.
- [ ] **Spell Accuracy** – Reduces spread or error in targeted spell direction.

#### ❌ Penalized Attributes (Weakened to reinforce the niche)

- [ ] **Max Health** – Lower base health, making the wizard fragile.
- [ ] **Armor Bonus** – Minimal armor gain; vulnerable to physical damage.
- [ ] **Melee Damage** – Deals poor damage with melee weapons.
- [ ] **Stamina** – Reduced stamina pool (not useful for dashing/blocking builds).
- [ ] **Stamina Regeneration** – Very slow recovery of stamina (if used at all).
- [ ] **Block Efficiency** – Ineffective when using shields or physical blocks.
- [ ] **Threat Management** – Struggles to lose aggro or redirect it.
- [ ] **Summon Limit** – Has limited or no access to minion-based mechanics.
- [ ] **Healing Received** – May receive reduced healing due to magical volatility or class balance.
- [ ] **Weapon Mastery** – Poor scaling with non-magical weapons or tools.


---

### ✨ Healer Archetype – Attribute List

#### ✅ Primary Attributes (Enhanced by the archetype)

- [ ] **Healing Power** – Increases the amount healed by spells and abilities.
- [ ] **Healing Radius** – Increases the area of effect for healing or cleansing spells.
- [ ] **Healing Over Time (HoT)** – Enhances regeneration-style healing effects.
- [ ] **Support Spell Power** – Increases effectiveness of buffs, barriers, or cleansing.
- [ ] **Cleanse Power** – Enhances removal of debuffs, poisons, and crowd control.
- [ ] **Protective Aura Strength** – Boosts damage resistance or healing for nearby allies.
- [ ] **Revive Range** – Allows casting revive spells from greater distances.
- [ ] **Casting Stability** – Reduces interruptions from taking damage while casting.
- [ ] **Critical Heal Chance** – Chance for healing spells to restore more than expected.

#### ❌ Penalized Attributes (Weakened to reinforce the niche)

- [ ] **Direct Damage** – Offensive spells or attacks deal significantly less damage.
- [ ] **Armor Bonus** – Lower natural armor, making healers more fragile.
- [ ] **Damage Resistance** – Takes more damage compared to tanks or melee classes.
- [ ] **Threat Generation** – Generates less aggro; hard to pull enemy focus.
- [ ] **Critical Hit Chance** – Crits for weapon attacks or offensive spells are reduced.
- [ ] **Stamina** – Lower stamina for dodging, blocking, or sprinting.
- [ ] **Summon Limit** – May lack strong summoning capacity (unless nature-themed).
- [ ] **Crowd Control Resistance** – Slightly more vulnerable to stuns and silence.
- [ ] **Weapon Mastery** – Poor scaling with melee and ranged weapons.

---

### 🛡️ Tank Archetype – Attribute List
#### ✅ Primary Attributes (Enhanced by the archetype)
- [ ] **Armor Bonus** – Flat bonus to armor value.
- [ ] **Block Efficiency** – Reduces stamina or mana cost when blocking.
- [ ] **Shield Strength** – Increases durability or absorption capacity of shields.
- [ ] **Block Cooldown Reduction** – Reduces cooldown or recovery time after blocking.
- [ ] **Taunt Power** – Increases the chance of enemies targeting the tank instead of allies.
- [ ] **Knockback Resistance** – Reduces or nullifies knockback effects from enemies.
- [ ] **Fortify Chance** – Chance to temporarily gain bonus armor or resistance when hit.
- [ ] **Guard Break Resistance** – Reduces chance of block being broken by heavy attacks.
- [ ] **Damage Reduction Cap** – Increases the maximum % of total damage reduction you can stack.

#### ❌ Penalized Attributes (Weakened to reinforce the niche)
- [ ] **Summon Limit** – Limited or no ability to command summoned allies.