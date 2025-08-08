## Minecraft

### Movement

- [x] **Movement Speed** — Speed of movement in some unknown metric.
  - 💬 Not to be confused with Sprinting Speed
  - 💬 Can be affected by Epic Fight's Weight (kind of an armor attribute, not a player one)
- [x] **Jump Strength** — Jump strength in some unknown metric
- [x] **Knockback Resistance** — The scale of horizontal knockback resisted from attacks and projectiles. Vertical knockback is not affected. Does not affect explosions
  - 💬 Netherite armor has some level of knockback resistance.

### Offensive

- [x] **Attack Damage** — Damage dealt by attacks, in half-hearts. This attribute is not found on passive mobs and golems
- [x] **Attack Knockback** — Knockback applied to attacks. Applies only to mobs with physical attacks.
- [x] **Attack Speed** — Player only. Determines recharging rate of attack strength. Value is the number of full-strength attacks per second

### Defensive

- [x] **Maximum Health** — Increases total health pool.
- [ ] **Stamina** — Resource used for blocks, dashes, and shield abilities.
  - 💬 Integrate with Epic Fight's stamina for attribute changes?
- [x] **Armor** — Armor defense points. An entity can have the armor attribute without actually wearing any armor items.
- [x] **Armor Toughness** — Decreases defense reduction done by high-damaging attacks.
  - 💬 Normally, armor nullifies a lesser portion of damage from attacks that deal greater damage.
  - 💬 Armor toughness resists this effect, mitigating the power of strong attacks.
  - 💬 By default, only diamond armor provides toughness, with each piece granting +2 toughness. Also netherite.
  - 💬 As toughness increases, the amount of defense reduction done by high-damaging attacks is diminished.
  - 💬 And as toughness approaches a very high value (through commands), the defense reduction caused by high-damaging attacks becomes negligible.

### Support

- [x] **Luck** — Affects the results of loot tables using the quality or bonus_rolls tag (e.g. when opening chests or chest minecarts, fishing, and killing mobs)

---

## Puffish Attributes

### Movement

- [ ] **Jump** — increases the jump high of the player
  - 💬 Why does this exist? Doesn't minecraft have its own "Jump Strength"?
- [x] **Sprinting Speed** — increases sprinting speed of the player
- [ ] **Stealth** — decreases distance of being detected by entities
  - 💬 Add sounds made to this too
  - 💬 Make it work with spells and skills.
- [x] **Fall Reduction** — es fall damage, by decreasing fall distance in blocks

### Defensive

- [x] **Health Regeneration** — Flat regeneration per second or based on max hp.
- [ ] **Resistance** — deceases amount of taken damage.
  - 💬 Implement a cap to damage resistance (since spells could increase resistance beyond balancing tree)
- [ ] **Magic Resistance** — deceases amount of taken magic damage.
  - 💬 Make sure it is integrated with Iron's
- [x] **Melee Resistance** — deceases amount of taken melee damage.
- [ ] **Ranged Resistance** — deceases amount of taken ranged damage.
  - 💬 Make sure it is not applied to spells/magic damage


### Offensive

- [x] **Melee Damage** — Increases damage dealt using melee weapons. Damage is considered melee if damage source is direct and damage type is not in minecraft:is_projectile tag.
- [x] **Ranged Damage** — Increases damage dealt using ranged weapons. Damage is considered ranged if damage source is indirect or damage type is in minecraft:is_projectile tag.
- [ ] **Knockback** — increases knockback power of the player, increasing knockback distance on melee hits.
  - 💬 Why does this exist? Doesn't minecraft have its own "Attack Knockback"?
- [ ] **Armor Shred** — decreases the armor points for the attacked entity.
  - 💬 It is not permanent, right?
- [ ] **Toughness Shred** — decreases the toughness points for the attacked entity.
- [x] **Resistance Shred** — decreases resistance attribute for the attacked entity.
- [] **Magic Resistance Shred** — decreases magic resistance attribute for the attacked entity.
  - 💬 Make sure it is integrated with Iron's
- [x] **Melee Resistance Shred** — decreases melee resistance attribute for the attacked entity.
- [ ] **Ranged Resistance Shred** — decreases ranged resistance attribute for the attacked entity.
  - 💬 Make sure it is not applied to spells/magic damage
- [x] **Attack Speed** —
- [ ] **Bow Projectile Speed** — increases bow projectile speed.
  - 💬 Should actually add a "Ranged Projectile Speed" for all things ranged? What about tridents?
- [x] **Crossbow Projectile Speed** — increases crossbow projectile speed.

### Support

- [ ] **Healing** — increases health that is restored by any kind of healing.
  - 💬 Make sure it is integrated with Iron's spells
- [x] **Life Steal** — increases health restored relative to dealt damage.

### Spells
- [ ] **Aura Spells** - Spells with effects centered on the caster
  - 💬 Probably can scale distance with spell power
- [ ] **Spell Range** - Increases spell ranges
  - 💬 Sounds like a pain in the ass to implement, but...

---

## Epic Fight

Just for clarity, Epic Fight mostly have SKILLS, not attributes. I'm listing some relevant ones here (since I will be making attributes to scale them).

### Armor
- [ ] **Weight** — This attribute shortens the stun time when hit, but increases the stamina consumption of skills and decreases attack speed. Items with high attack speed will be affected more. Mostly comes from armor.
  - 💬 Make it be a debuff to stealth


### Skills

- [ ] **Bloodlust** — Temporary buffs when slaying enemies (e.g., speed, regen, attack power).
  - 💬 Check this, I think it is a skill
- [ ] **Parry Window** — Increases timing window to successfully parry attacks.
  - 💬 Must be a skill
- [ ] **Kiting Control** — Slows or roots enemies on hit to keep distance.
  - 💬 Sounds like a good skill do make. Shooting at the food and what-not
- [ ] **Mark Target** — Allows you to designate enemy targets from farther away.
  - 💬 Mark target in general should be a skill. Useful for archers, rogues and summoners
  - 💬 Probably some level of PVP invisibility unless specifically within some FOV
  - 💬 Gives a debuff to targetd creature stealth, maybe a VERY LIGHT glow effect or visual cue
  - 💬 What is the need for a "mark target range" attribute? Maybe just implement evolving skills?
  - 💬 Probably some connection with "Tracking Vision" attribute
- [ ] **Ally Vision** — Reveals ally health bars and statuses within a wide radius.
  - 💬 Probably a passive skill
  - 💬 What is the need for a "ally vision radius" attribute? Maybe just implement evolving skills?
- [ ] **Hide** - Skill that temporarily increases stealth attribute OR decreases AI chance of detection.
  - 💬 Probably some level of PVP invisibility unless specifically within some FOV
  - 💬 What is the need for a "hide radius" attribute? Maybe just implement evolving skills?
- [ ] **Taunt** — Make nearby enemies focus on you
  - 💬 What is the need for a "taunt radius" attribute? Maybe just implement evolving skills?
- [ ] **Unstoppable** — Can ignore crowd control or status effects while enraged.
  - 💬 What is the need for a "unstoppable duration" attribute? Maybe just implement evolving skills?
- [ ] **Combo Power** — Effectiveness of chained melee attacks.
  - 💬 I think this is an epic fight skill, don't know if would work well as an attribute anyway

---

## Iron's Spells N Spellbooks

### Defensive
- [ ] **Spell Resist** — resist spell effects
  - 💬 How does it interact with Puffish's Magic Resistance?
- [ ] **School Magic Resist** — resist spell effects specific to a school of magic
  - 💬 Why the fucking name is different

### Offensive

- [x] **Spell Power** — Scales spell effects (heals and damage mostly)
- [x] **School Spell Power** — Scales spell effects specific to a school of magic
- [x] **Cast Speed** — Slower casting time if they do use spells (clunky magic use).
- [ ] **Summon Damage** — Increases damage dealt by summons.
  - 💬 How do we do non-magical summons? Probably bonding random mobs in the wild.

### Support

- [x] **Max Mana** — increases maximum mana
- [x] **Mana Regeneration** — increases mana regeneration rate
- [ ] **Spell Cooldown Reduction** — reduces cooldown of spells
  - 💬 Adjust name for clarity in iron's
  
### Spells

- [ ] **Heal Spells** — Allow them to self-target
  
---

## OA

### Movement

- [ ] **Movement Cooldown Reduction** — Reduce cooldown effects on movement skills/abilities. Not applicable to spells.
  - 💬 Will required some categorizing of all shit between the other 3 mods
- [ ] **Strength** — Handling heavy armor (weight armor attribute from epic fight).

- [ ] **Movement Spell Power** — Scales movement spell effects (buffs, barriers, or cleansing).
  - 💬 Will required some categorizing of all shit between the other 3 mods
- [ ] **Movement Spell Cooldown Reduction** — Reduce cooldown effects on movement spell effects.
  - 💬 Will required some categorizing of all shit between the other 3 mods

### Support

- [ ] **Support Cooldown Reduction** — Reduce cooldown effects on movement skills/abilities. Not applicable to spells.
  - 💬 Will required some categorizing of all shit between the other 3 mods
- [x] **Damage Absorption Radius** — Radius in which nearby allies benefit from your damage resistance.
- [ ] **Damage Absorption Strength** — Scales how much damage you absorb from allies.
- 💬 Fix name
- [ ] **Threat Generation** — Increases aggro generation; enemies focus more on you.
  - 💬 Not necessarily a taunt. It just nudges enemy AI to target you. A taunt would **make** them change target.
- [ ] **Critical Heal Chance** — Chance for healing effects to restore more than expected.
  - 💬 So.. Foods and potions. Beacons?
  - 💬 Integrate with Iron's spells
- [ ] **Biome Affinity Strength** — Buffs in specific biomes or near plants.
  - 💬 Probably should come with a datapack to determine which biomes and which buffs.
  - 💬 Also has the reversal, where you get a debuff in a biome.
- [ ] **Weather Affinity Strength** — Buffs based on weather (e.g. rain = healing).
  - 💬 Probably should come with a datapack to determine which weather and which buffs.
  - 💬 Also has the reversal, where you get a debuff in a weather.

- [ ] **Support Spell Power** — Scales support spell effects (buffs, barriers, or cleansing).
  - 💬 Will required some categorizing of all shit between the other 3 mods
- [ ] **Support Spell Cooldown Reduction** — Reduce cooldown effects on support spell effects.
  - 💬 Will required some categorizing of all shit between the other 3 mods

### Defensive

- [ ] **Defensive Cooldown Reduction** — Reduce cooldown effects on movement skills/abilities. Not applicable to spells.
  - 💬 Will required some categorizing of all shit between the other 3 mods
- [ ] **Thorns** — Returns a portion of melee damage back to attackers.
  - 💬 Make it MELEE ONLY
- [ ] **Block Efficiency** — Increate shild block efficiency (and reduce shield damage taken).
- [ ] **Stamina Regeneration** — Rate of stamina recovery over time.
- [ ] **Tenacity** — Resist crowd control effects.
  - 💬 Probably just harmful effects in general
  - 💬 Does include spell effects.
- [ ] **Armor Efficiency** — Efficiency of armor scaling. Not really just bonus armor attribute, but a better scaling of armor.
  - 💬 Maybe call "Armor Efficiency", then we could increase it for some folks too.
  - 💬 Maybe tank x barbarian is the difference between armor efficiency and lifesteal.
  - 💬 Minecraft DO have armors, and tanks should need to use them. Barbarians using armor should be a detriment.
  - 💬 So tanks have more Armor Efficiency and some resistance.
  - 💬 Barbarians have life steal (and rage scaling) and some resistance.
  
- [ ] **Defensive Spell Power** — Scales defensive spell effects (buffs, barriers, or cleansing).
  - 💬 Will required some categorizing of all shit between the other 3 mods
- [ ] **Defensive Spell Cooldown Reduction** — Reduce cooldown effects on defensive spell effects.
  - 💬 Will required some categorizing of all shit between the other 3 mods

### Offensive

- [ ] **Offensive Cooldown Reduction** — Reduce cooldown effects on movement skills/abilities. Not applicable to spells.
  - 💬 Will required some categorizing of all shit between the other 3 mods
- [ ] **Crowd Control Potency** — Enhances strength and duration of slows, stuns, or roots from spells.
  - 💬 Probably just harmful effects in general
  - 💬 Does include spell effects.
  - 💬 Does include epic fight skills.
- [ ] **Critical Damage Multiplier** — Boosts how much extra damage critical hits deal.
- [ ] **Execution Damage** — Bonus damage to low-health enemies.
- [ ] **Backstab Bonus** — Bonus damage from behind or while undetected.
  - 💬 Somehow show the player when he is hidden (plug into stealth, probably)
- [ ] **Disarm Chance** — Chance to disable or interrupt enemy abilities.
  - 💬 What about weapons?
- [ ] **Bleed Effectiveness** — Bleed duration or damage.
- [ ] **Weak Spot Bonus** — Bonus damage to enemy weak spots.
  - 💬 Will probably require a datapack to determine "weak spots". (Always default to head and groin)
- [ ] **Tracking Vision** — Highlights detected or damaged targets.
  - 💬 Tricky... But good.
  
- [ ] **Rage Generation** — Builds up rage when taking or dealing damage.
  - 💬 Acts like another resource bar.
  - 💬 Maybe put it above hunger. Hunger could be frozen as one enters rage, btw (since regeneration would now come from rage).
- [ ] **Rage Power** — Bonus damage, lifesteal, or resistance while enraged.
- [ ] **Berserk Threshold** — Enables rage state below a certain health percentage.
  
- [ ] **Offensive Spell Power** — Scales offensive spell effects (buffs, barriers, or cleansing).
  - 💬 Will required some categorizing of all shit between the other 3 mods
- [ ] **Offensive Spell Cooldown Reduction** — Reduce cooldown effects on offensive spell effects.
  - 💬 Will required some categorizing of all shit between the other 3 mods
- [ ] **Multi-Cast Chance** — Chance to cast a spell twice in rapid succession.
  - 💬 Reduced or no mana cost?
- [ ] **Spell Critical Chance** — Chance for spells to deal bonus (critical) damage.
- [ ] **Spell Area of Effect Radius** — Expands the effective range of area-based spells.
- [ ] **Ward Power** — Increases strength or durability of magical shields/barriers.
- [ ] **Spell Penetration** — Ignores a portion of target's resistances or armor.
  - 💬 Include all types of resistances and armor.
- [ ] **Spell Projectile Speed** — Increases speed of ranged spells that act as projectiles.
  - 💬 Most ranged damage (if not all) should somewhat act as projectiles. Meaning that they eventually fall like arrows.
- [ ] **Casting Stability** — Resistance to being interrupted while channeling or casting.


### Summons

- [ ] **Summon Limit** — Maximum number of summons allowed.
- [ ] **Summon Power** — Damage/effectiveness of summons.
  - 💬 Probably comes with a datapck do determine at which rate the "power" buffs which attributes of the summon.
- [ ] **Summon Maximum Health** — HP of summoned units.
  - 💬 HP could be buffed separately to allow for ("I REALLY dont want my pets do die")
- [ ] **Summon Duration** — How long summons last.
- [ ] **Summon Cooldown Reduction** — Shorter cooldowns between summon casts.
- [ ] **Command Radius** — Distance you can control/direct summons.