# M3 · Workshop overhaul

**04a** · [Merged PR #32](https://github.com/sebasjuricek/Exora/pull/32) · [Current stages](PROGRESSION.md#age-i--workshop) · [Motion and sound](images/workshop/motion.mp4) · [Production master](../art/workshop/generate.py)

| Main after PR #31 | Workshop overhaul |
| --- | --- |
| ![Previous press in the test yard](images/workshop/before.png) | ![New press with the same view and copper stock](images/workshop/press.png) |
| ![Previous menu](images/workshop/before-panel.png) | ![New menu with two blanks queued, one in progress and a plate ready](images/workshop/panel.png) |

## Assignment

Make the first shaft an achievable project with vanilla supplies. Give the player a quick way to prepare stock, keep the physical crank useful and leave a clear reason to build an Electric Press. This review covers [04a](ROADMAP.md#m3--workshop-overhaul) on `codex/exora-2-workshop-overhaul` from `d35c08a`, including the shared hand parts, working art, discovery, recovery and tests. The [M1 bench contract and M2 studies](FOUNDATIONS.md) supply 02c and 03b. The frame, grip and two trays have their own [small contract](ARCHITECTURE.md#mechanical-press-contract--m3).

Use Java 21 and the existing NeoForge pins. Keep the grid route and optional integrations. Acceptance covers the first plate and shaft, sixteen plates by each route, blocked output, release, unload, recovery and contention. The verification and reproduction sections record evidence and limits. Deliver for review against main. M4, later ages and merging are outside this change.

## Operating the press

1. Craft a **Workshop Hammer**, **Mechanical Press** and **Hand Crank**. Place the frame with room in front. Fit the handle to the copper socket. Iron unlocks the hammer recipe in the vanilla book.
2. Craft one blank from the hammer and an iron or copper ingot, then use the blank on the frame. For a batch, put the hammer in your offhand and use the ingots directly on the frame. **Up to 16** become queued blanks per use. Split the stack for a smaller order. Each accepted ingot spends one use of the 64-use tool. A nearly empty hammer or full queue limits the batch. Incompatible stock stays in hand.
3. Empty your main hand. Tap the crank for one stroke or hold Use to finish **one** blank. Four strokes make a standard plate. Release and press again for another. Look away or let go to stop. A redstone signal pauses the drive. Another player can finish a job.
4. Open the frame empty-handed. The left slot holds the queue, the center shows completed work and the right tray holds real plates. **Target** previews the result. Hover the gauge for instructions or click it with JEI. Press **P** for the ports. Feed above, extract below and read tray fullness with a comparator.
5. Sneak-use the frame empty-handed to unload the queue. This gesture used to cancel a job when the queue was empty. Now only the starter can choose **Recover blank** and confirm within four seconds. This returns the blank and loses its strokes. A completed but blocked job settles when the tray clears. No further turn is needed.

| Drive socket before mounting | Port view | Confirming recovery |
| --- | --- | --- |
| ![Bare press](images/workshop/bare.png) | ![Feed and output directions](images/workshop/ports.png) | ![Confirmation for the current reservation](images/workshop/confirm.png) |

## Balance

**The bill stays the same.** The bottleneck was moving stock between the grid, hand and tray, then judging where to stop. Direct forming removes the transfer and an entire visit to the crafting grid on repeat orders. It checks the installed two-input shapeless recipe and matching press recipe. Replacing a recipe with a different type can disable this shortcut. Keep the ordinary crafting path for packs. Workshop items and recipe IDs, tags, costs, yields, durability, hopper directions and the Dynamo's existing operation remain available. No new currency, tool tier, mandatory book, electrical machine or powered ingot recipe was introduced. The unsafe sneak-cancel shortcut and unlimited pressing on one held key were removed.

| Milestone | Cumulative supplies from a crafting table | What remains or moves forward |
| --- | --- | --- |
| Hammer, press and crank | 3 iron ingots, 2 iron nuggets, 1 copper ingot, 3 sticks, 2 planks, 5 cobblestone | One 64-use hammer, one press and one transferable crank |
| First plate and shaft | 4 iron ingots, 3 nuggets, 1 copper, 4 sticks, 2 planks, 5 cobblestone | One iron blank, four strokes, then plate + stick + nugget. Start with five whole iron ingots and split one for six spare nuggets. Hammer has 63 uses left. |
| Dynamo and Electric Press | 9 iron ingots, 5 nuggets, 3 copper, 5 sticks, 2 planks, 6 cobblestone and 4 fired bricks | Six iron plates supply two shafts and four structural plates. Two copper plates give four wire. Four bricks give four insulators. Eight blanks, two wire crafts and four brick crafts leave 50 hammer uses. |

Smelt iron and copper first. Clay balls fire into bricks. Gathering time, workstation tools, furnace construction and smelting fuel are outside the bill. Ten whole iron ingots cover the pair with four spare nuggets. Face the two rear connections together. Transfer the crank to the Dynamo. Eight 80 FE turns pay for the next electrical plate. Coal becomes attractive for unattended work.

### Sixteen plates

Count from first accepted stroke to last accepted stroke unless stated. At 20 ticks per second the following times exclude crafting, loading, pickup and walking. Every route still consumes 16 matching ingots and 16 hammer uses for 16 blanks. The fueled test supplies those blanks directly. The existing powered machine cannot yet take raw ingots.

| Trial | Crank actions | Observed interval | Interpretation |
| --- | --- | --- | --- |
| PR #31 client, Use held across the queue | 1 continuous hold, 64 accepted strokes | 252 ticks · 12.60 s | Old vanilla repeat crossed blank boundaries. Measured in a separate checkout of `d35c08a` with the same copper order and fixed aim. |
| Discrete manual control | 64 taps | 252 ticks · 12.60 s | Dedicated test at the four-tick cooldown. No human reaction time. |
| Assisted manual, dedicated | 16 starts and 48 validated continuations | 252 ticks · 12.60 s | Earliest legal schedule. No next-blank grant after completion. |
| Assisted manual, client | 16 holds with a release after each | 345 ticks without GeckoLib and 346 with both guides · 17.25–17.30 s | Real client key state, integrated server and a five-tick gap before the next hold. |
| Existing coal source and Electric Press | No crank actions after feed | 641 ticks · 32.05 s | Direct connection, 640 working ticks plus startup. 10,240 FE charged. Two coal loaded. |

**Tradeoff.** Sixteen holds remove 48 deliberate presses compared with discrete taps. A player who already held Use continuously must now release between plates. The old repeat was faster and less deliberate. This stopping point lets an operator handle a single shared order without spending the next blank. Shift-crafting also existed, so the grid comparison makes no claim of 16 mandatory clicks. The reason to choose coal here is free attention. At settlement 274 burn ticks and 2,384 stored FE remained. At 24 FE per tick, `(800 − 274) × 24 − 2,384 = 10,240`. The second coal was only partly burned.

## Art and interaction

The old dark frame hid much of the die behind a large wooden grip. The new open throat puts the bright steel guides on either side of the stock. Graphite feet and the deep enamel bridge keep the machine grounded. Brass collars locate sliding surfaces. Copper identifies the socket and indexed flywheel. A red handle marks the part the player touches. The small maker plate and the three lines on the panel repeat the same shape. The warm porcelain [alternative](ASSET_CENSUS.md#finish-decision) remains a study for another family.

- The baked press frame has 39 boxes. The four-box ram travels 3.25 model pixels, reaching contact at 40% of the stroke. Its return takes longer. The 20-box wheel indexes by a quarter turn. A four-box static mount carries a seven-box crank arm. The master checks the swept wheel and grip radii and the die clearance. Only moving parts and stock need live submission. No GeckoLib dependency for this family.
- The eight 32-pixel sprites distinguish thick chamfered blanks from thin stamped plates with corner holes. The hammer, collared shaft, coiled wire and stacked ceramic remain readable in the hotbar. The illustration uses the same model coordinates. One original master owns 39 model, texture and guide exports plus five mono 44.1 kHz cues. The [census](ASSET_CENSUS.md) tracks them.
- Short [load](../src/main/resources/assets/exora/sounds/workshop/stock.ogg), [form](../src/main/resources/assets/exora/sounds/workshop/form.ogg), [impact](../src/main/resources/assets/exora/sounds/workshop/stroke.ogg), [finish](../src/main/resources/assets/exora/sounds/workshop/finish.ogg) and [stop](../src/main/resources/assets/exora/sounds/workshop/stop.ogg) sounds have subtitles and no continuous loops. A released pending grip gives a quiet local stop. The final successful stroke gives a ring and two small flecks. Setting Screen Effects to zero stops the wheel, ram and crank motion. Stock, numeric progress, tooltips and text still work.
- The panel uses a dark recessed tray, warm intake, mint output and labels alongside color. The segmented gauge is a fraction of actual work, including custom costs. The number shows exact strokes for ordinary recipes. The preview never occupies a real slot. Hints on all ten Workshop items and the vanilla recipe book cover the route without optional mods.

| In-game illustrated page | Installation and hoppers | JEI from the gauge |
| --- | --- | --- |
| ![Press instructions](images/workshop/guide.png) | ![Mounting diagram](images/workshop/setup.png) | ![Pressing category](images/workshop/jei.png) |

[Five-second demonstration](images/workshop/motion.mp4) · [Queue after the return](images/workshop/ready.png). The clip shows the final three strokes of an interrupted order and a full four-stroke run. A development driver invoked the real handle interaction at two cadences. The 100 Minecraft frames play at 20 fps. The isolated production cues were synchronized afterward. The clip does not measure the sound mix at a player's listening position.

## Cost

Measured in the integrated client at 1440 × 900, FOV 48, render and simulation distance 5, VSync off, RTX 4070 Laptop GPU. A fixed camera looks over [the test floor](images/workshop/grid.png). Each stage waits 42 ticks and discards 60 frames before timing 180. Moving scenes replay client block events every four ticks, with stock and no work, audio or network traffic. Idle includes the block entity renderers. Frame intervals include scheduling and display wait. Render-thread allocation includes the rest of the game.

| Pairs | Mode | Median / p95 ms | Render bytes per frame |
| --- | --- | --- | --- |
| 0 | Empty floor | 0.540 / 0.976 | 124,300 |
| 1 | Idle | 0.578 / 0.947 | 138,046 |
| 1 | Moving | 0.507 / 0.964 | 136,925 |
| 16 | Idle | 0.993 / 1.254 | 232,300 |
| 16 | Moving | 0.950 / 1.212 | 232,239 |
| 64 | Idle | 2.411 / 3.603 | 547,606 |
| 64 | Moving | 2.431 / 3.541 | 541,707 |
| 64 | Motion disabled | 2.527 / 3.623 | 537,612 |

[Initial sample](images/workshop/cost-initial.csv) · [Revised sample](images/workshop/cost.csv). The first 64 moving pairs allocated 1,273,988 bytes per frame. Reusing uniform lighting arrays for the three rigid parts cut that to 541,707. The renderer still resolves baked models each draw for resource reloads. The initial median and p95 were 2.273 and 2.866 ms, both lower than the second run. These short runs support a reduction in allocation only. They do not predict throughput in a large active multiplayer factory.

## Verification

| Check | Actual result |
| --- | --- |
| Build and offline validation | Java 21.0.12, NeoForge 21.1.268, Minecraft 1.21.1. Clean Gradle build. 208 recipes and 37 industrial prerequisites reachable. Petroleum ledger, foundry, petroleum, meter, foundation, Workshop, sound, rotor clearance and asset census checks passed. |
| Dedicated GameTests | 146 required tests in each of default, native without GeckoLib, and JEI + Patchouli. This is the same suite repeated in three configurations. |
| [WorkshopRouteTest](../src/gameTest/java/exora/industry/WorkshopRouteTest.java) | Real crafting result slots and a counted supply ledger through both electrical machines. Checked 16 holds, 64 taps, replay, expiry, too-early input, a second user, detachment, block entity reload, stale recovery, mixed stock, the last three hammer uses, 63/64 queue and four invalid save cases. |
| [WorkshopPressTest](../src/gameTest/java/exora/industry/WorkshopPressTest.java) | Hopper retry after a full output, both metals, old save, redstone pause, shared crank, owner-only cancellation, dismantling and exact returned stock. [Powered trial](../src/gameTest/java/exora/industry/RepeatProductionTest.java) balances the generator and press against the order. |
| Integrated survival | The [starter fixture](../src/gameTest/java/exora/client/WorkshopStart.java) clears inventory, supplies five iron ingots and counted materials, uses crafting results, places both block items, loads the blank and drives the crank with the client Use binding. Checked first shaft, six nuggets remaining and one hammer wear, with and without help mods. |
| Interaction and restart | One long hold stopped with three queued. A short hold left one stroke. The actual menu returned one blank after two button presses. A subsequent launch verified one queued, one reserved at 1/4, one finished and the original operator's right to recover. The gauge opened JEI with both pressing recipes. Patchouli opened both illustrated spreads. |
| Media | Inspected unmodified Minecraft captures. Corrected the initial rim sweep, cropped guide illustration and ambiguous result label. Decoded 100 video frames and the AAC audio track. Five mono Ogg exports passed signal and reproducibility checks. |

### Limits and residual risk

These are scripted survival, render and server tests. No human fresh-spawn mining session, remote two-client latency trial, third-party claim mod, hard crash during a disk write, actual distant chunk unload under multiplayer load or low-end hardware run was performed. Unload coverage uses removal and reconstruction of the entity with its saved record. Multiplayer coverage uses separate server-side test players. The restart closed the integrated server normally. Verify custom packs, long translations, accessibility and feel in player review. Patchouli warns about JEI keybindings. The press gauge and book pages were tested independently. Book-to-JEI keyboard shortcuts remain unverified.

**Fixture correction.** On some returning-player runs the test reset the server's selected slot to 0 while the client cached slot 8. The server saw the returned blank and correctly stopped after one more tap at 2/4. Comparing both inventories identified the cause. The driver now sends the vanilla slot-change packet and asserts that both sides agree on the empty hand before resuming. It sends the mouse press as well as the held state and keeps the timed operator in survival. The server's empty-hand check remains in force.

## Reproduction

Use the [pinned Python environment and command list](../CONTRIBUTING.md). Run from the repository root. Use `gradlew.bat` on Windows. Give each client run focus and allow it to close before starting another. Do not rebuild classes in the same checkout while a game process is using them.

```sh
python -B art/workshop/generate.py --check
python -B tools/asset_census.py --check
./gradlew clean build
./gradlew runGameTestServer
./gradlew runGameTestServer -PwithoutGeckoLib
./gradlew runGameTestServer -PwithJei -PwithPatchouli
./gradlew runClient -PworkshopStudy=run
./gradlew runClient -PworkshopStudy=batch -PwithoutGeckoLib
./gradlew runClient -PworkshopStudy=guide -PwithJei -PwithPatchouli
./gradlew runClient -PworkshopStudy=cost
./gradlew runClient -PworkshopStudy=film
python -B art/workshop/encode.py
```

The [client driver](../src/gameTest/java/exora/client/WorkshopStudy.java) uses only the marked `Workshop-04a` world in `run/workshop`. Keep that directory disposable. A regular run leaves an interrupted order for the next launch. Captures and measurements land in `run/workshop/studies`. The encoder needs FFmpeg and writes `build/workshop.mp4`. Omit `--check` on the production master to regenerate assets. Review changes and then refresh the census. The baseline captures used PR #31 production sources with a temporary camera and input driver in a detached checkout. Both views use the same yard, time, position, facing, FOV and resolution. The historical driver is outside the distribution.

## M4 handoff

> Historical recommendations. Pick individual [Electrical stages](PROGRESSION.md#age-ii--electrical) as needed.

Begin with **04b** when authorized. Bring the existing 16-plate test and the exact first-pair bill forward. Compare the blank path with direct powered ingot feed, including hammer wear avoided, idle energy, startup, throughput and blocked recovery. Keep both Dynamo and coal starts viable. Test first contacts, wire, electronics, an empty Level I cell and its charging and recovery before tuning rates. Leave the crank useful for cold starts.

Then validate **04c** with two chests and protected reserve, **04d** with stopped steam and full byproduct trays, and **04e** with worn equipment, lighting and manual sampling. Use **05a–05c** to prove furnace construction by hand before adding the preview or setter. Carry the legible port roles, measured output and custody rules forward. Give electrical machines distinct connection and power diagnostics. No M4 implementation is part of this review.
