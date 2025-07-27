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

## 6. Ghost-Entity Death Marker

- **Spawn & Absorb**
    - [ ] Spawn `GhostEntity` at death spot when timer expires or fate accepted
    - [ ] Absorb items “lost” to void/lava/cactus/etc. into its inventory

- **Attribute Scaling & Armament**
    - [ ] Copy **every** player attribute (`maxHealth`, `attackDamage`, `armor`, `movementSpeed`, etc.) × configurable **attributeMultiplier** (default 1.2)
    - [ ] Equip a **spectral copy** of the most-used weapon (if not destroyed)—not dropped on ghost death

- **Visual Variants**
    - [ ] Configurable ghost model/texture variants
    - [ ] Optionally render ghost using the deceased’s player skin

- **Passive-Until-Provoked Behavior**
    - [ ] Passive by default—won’t attack unless attacked or a player remains within `ghostAggroRadius` (default 5 blocks) for > `ghostAggroDelay` (default 10 s)
    - [ ] Wander within `maxWanderRadius` (default 50 blocks)
    - [ ] Phase through walls for `phasingDuration` (default 3 s) with a `phasingCooldown` (default 30 s)
    - [ ] Stasis: never despawns; AI sleeps when no player within `stasisRadius` (default 100 blocks)

- **Drops on Death**
    - [ ] On player-kill, each contained stack has a per-item `dropChance` (default 50 %) to drop

_All ghost values are fully configurable via datapack/JSON._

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
