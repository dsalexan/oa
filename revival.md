## 1. Core Systems

- **Downed State**
    - [x] Intercept `LivingDeathEvent`, cancel death → “downed” (K.O.) state
    - [x] Freeze movement & disable most actions
    - [x] Start a configurable countdown timer (default 30 s)

- **Downed State Persistence**
    - [x] Store downed status via Capability/NBT
    - [x] Sync to client & server
    - [x] Continue timer while offline (`continueTimerWhileOffline`)

- **Revival Mechanic**
    - [x] Reviver within `rescueDistance` (default 3 m)
    - [x] Hold-to-revive for `rescueActionTicks` (default 40 ticks / 2 s)
    - [ ] **Consumable cost**: pull items (downed → reviver) per datapack/JSON
    - [x] **Prerequisite item**: non-consumable “license” (default Totem of Undying) per datapack/JSON

---

## 2. Configurability & Settings

- **Revival Cost**
    - [ ] Datapack/JSON–driven list of consumables + amounts

- **Reviver Prerequisite Item**
    - [x] Datapack/JSON config for the “revival license” (item or tag)
    - [x] Default = Totem of Undying

- **Rescue Parameters**
    - [ ] `rescueDistance` (meters)
    - [ ] `rescueActionTicks` (ticks)

- **Timer & Retry**
    - [x] `continueTimerWhileOffline`
    - [x] `disableInSingleplayer`
    - [x] `disableInLonelyMultiplayer`
    - **Consecutive K.O. Tweaks**:
        - [ ] `consecutiveKnockoutThresholdSeconds`
        - [ ] `multiplyTimerOnConsecutiveKnockout`
        - [ ] `resumeTimerOnConsecutiveKnockout`

- **Instant-Death Sources**
    - [ ] Configurable list of damage sources that bypass K.O. (`instantDeathSources`)

- **Respawn Effects**
    - [x] Potion-effect list on revive (e.g. hunger, weakness)
    - [x] Health & food restored on revive
    - [x] `glowOnKnockout`

- **Accept Fate Toggle**
    - [x] `allowAcceptingFate` to enable/disable the “Accept Fate” button

- **Revive Cooldown**
    - [ ] Configurable cooldown between revivals (per-player or global, default 60 s)

---

## 3. User Interface

- **Downed Player HUD**
    - [x] “You are downed!” overlay + countdown timer
    - [x] **Accept Fate** button (configurable delay before enable)

- **Reviver HUD**
    - [x] Show required consumables & source inventories
    - [x] Progress bar for hold-to-revive

---

## 4. Networking

- [x] `SetDownedStatePacket`
- [x] `StartRevivePacket`
- [x] `AcceptFatePacket`
- [x] `RevivalProgressPacket` (optional)
- [x] `ReviveCompletePacket`

---

## 5. Feedback & Polish

- [x] Particle + sound effects on K.O., revive-start, success, fail
- [x] Configurable respawn potion effects

---

## 6. The Revenant


### 🧬 Spawning & Absorption
- [ ] Hook into `LivingDeathEvent` to snapshot inventory
- [ ] Spawn `GhostEntity` at death point after timer or confirmation
- [ ] Absorb dropped/lost items from death scene
- [ ] Track dropped item despawn timers by chunk

### 📈 Attribute Scaling & Equipment
- [ ] Scale ghost stats from player attributes × multiplier
- [ ] Equip ghost with spectral version of key weapon
- [ ] Boost ghost based on absorbed item “value”

### 🧠 Behavior Logic
- [ ] Passive until provoked (via attack or proximity delay)
- [ ] Wander within `maxWanderRadius`
- [ ] Phase through blocks with cooldown
- [ ] Sleep AI when no player within `stasisRadius`

### 💀 Death & Drops
- [ ] Drop items with per-item `dropChance` on ghost death
- [ ] Add visual/audio feedback for dropped ghost loot

## 🎨 Visuals & Rendering
- [ ] Support multiple ghost models/textures (configurable)
- [ ] Optionally use deceased player’s skin
- [ ] Add transparency, glow, or other ghost effects


## ⚙️ Config & Datapack Integration
- [ ] `ghost_config.json` with all behavior/stats settings
- [ ] Optional `item_power_values.json` for fine-tuned item value mapping


---

## 7. Edge Cases & Abuse Prevention

- [ ] Handle logout/rejoin while downed or ghosts present
- [ ] Prevent revive-spam (per-reviver or global cooldown)
- [ ] PvP protections (e.g., attackers can’t rescue victims)
- [ ] Clean up on world reload/crash

---

## 8. Advancement & Statistics

- [ ] Track custom statistics (e.g., times revived, ghosts killed)
- [ ] Expose via `/scoreboard` or built-in Statistics screen
- [ ] Custom Advancement JSONs/triggers (e.g., “First Revival,” “Slain a Ghost”)

---

## 9. Sound Customization

- [ ] JSON-driven config mapping events → sound events:
    - Knockout start
    - Ghost spawn
    - Revival start
    - Revival success
    - Revival failure
