package exora.logistics;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.core.LoadedBlocks;
import exora.industry.FoundryEntity;
import exora.industry.FoundryMachines;
import exora.materials.FoundryMaterials;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@EventBusSubscriber(modid = Exora.MOD_ID)
@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HandlingTest {
    @GameTest(template = "steam_works_rig", timeoutTicks = 75)
    public static void occupiedRearBeltDoesNotPreventBottomCollection(GameTestHelper h) {
        var rig = new Line(h);
        var lathe = rig.belt.south();
        rig.level.setBlockAndUpdate(lathe, FoundryMachines.POWER_LATHE.get().defaultBlockState()
                .setValue(HandlingBlock.FACING, Direction.SOUTH));
        var feed = rig.port(lathe, Direction.SOUTH);
        var energy = rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, lathe, Direction.EAST);
        rig.level.setBlockAndUpdate(rig.sorter, Blocks.STONE.defaultBlockState());
        var belt = rig.port(rig.belt, Direction.UP);
        h.assertTrue(belt.insertItem(0, new ItemStack(Items.IRON_INGOT), false).isEmpty(), "Rear obstruction");
        h.assertTrue(feed.insertItem(0, FoundryMaterials.STEEL_INGOT.toStack(), false).isEmpty(), "Feed");
        for (int i = 1; i <= 40; i++) h.runAfterDelay(i, () -> energy.receiveEnergy(48, false));
        h.runAfterDelay(50, () -> {
            var result = rig.port(lathe, Direction.DOWN).extractItem(0, 64, false);
            h.assertTrue(ItemStack.matches(result, FoundryMaterials.STEEL_ROD.toStack(2))
                    && rig.port(lathe, Direction.NORTH).extractItem(0, 64, false).isEmpty()
                    && belt.getStackInSlot(0).is(Items.IRON_INGOT), "Duplicated or displaced stock");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 130)
    public static void localStopAndLatheToSortedCrate(GameTestHelper helper) {
        var rig = new Line(helper);
        var lathe = rig.belt.south();
        var control = lathe.east();
        rig.level.setBlockAndUpdate(control, Handling.INDUSTRIAL_CONTROLLER.get().defaultBlockState());
        rig.level.setBlockAndUpdate(lathe, FoundryMachines.POWER_LATHE.get().defaultBlockState()
                .setValue(HandlingBlock.FACING, Direction.SOUTH));
        var feed = rig.port(lathe, Direction.UP);
        var power = rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, lathe, Direction.WEST);
        var rod = FoundryMaterials.STEEL_ROD.toStack();
        rig.gate().use(rig.player, rod);
        helper.assertTrue(feed.insertItem(0, FoundryMaterials.STEEL_INGOT.toStack(), false).isEmpty(), "Lathe input refused");
        rig.toggle(control);
        helper.assertTrue(rig.level.hasNeighborSignal(lathe) && power.receiveEnergy(48, false) == 0,
                "Industrial Controller did not hold the lathe");
        rig.toggle(control);
        for (int t = 1; t < 52; t++) helper.runAfterDelay(t, () -> power.receiveEnergy(48, false));
        helper.startSequence().thenExecuteAfter(94, () -> {
            helper.assertTrue(((FoundryEntity) rig.level.getBlockEntity(lathe)).completedBatches() == 1, "Wrong batch count");
            helper.assertTrue(ItemStack.matches(rod.copyWithCount(2), rig.port(rig.right, Direction.WEST).extractItem(0, 8, false)),
                    "Turned rods never reached the matching lane");
            helper.assertTrue(rig.gate().cargo().isEmpty() && rig.port(rig.belt, Direction.DOWN).getStackInSlot(0).isEmpty()
                    && rig.crate(rig.ahead).isEmpty() && rig.crate(rig.right).isEmpty(), "Extra or misdirected rods");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 100)
    public static void namedFilterPartialDeliveryAndBackpressure(GameTestHelper helper) {
        var rig = new Line(helper);
        var parcel = new ItemStack(Items.IRON_INGOT, 12);
        parcel.set(DataComponents.CUSTOM_NAME, Component.literal("Heat 14"));
        var crate = rig.crate(rig.right);
        crate.setItem(0, parcel.copyWithCount(61));
        for (int i = 1; i < crate.getContainerSize(); i++) crate.setItem(i, new ItemStack(Items.STONE, 64));
        var input = rig.port(rig.sorter, Direction.UP);
        helper.assertTrue(input.insertItem(0, parcel, false).getCount() == 12, "Unconfigured gate took stock");
        rig.gate().use(rig.player, parcel);
        helper.assertTrue(input.insertItem(0, parcel, true).getCount() == 4 && rig.gate().cargo().isEmpty()
                && input.insertItem(0, parcel, false).getCount() == 4 && parcel.getCount() == 12, "Bad intake budget");
        helper.assertTrue(rig.port(rig.sorter, Direction.DOWN).extractItem(0, 8, false).isEmpty(), "Stole moving stock");
        helper.startSequence().thenExecuteAfter(4, () -> {
            rig.reload(rig.sorter);
            helper.assertTrue(ItemStack.matches(rig.gate().sample(), parcel.copyWithCount(1)), "Sample lost on reload");
        }).thenExecuteAfter(24, () -> {
            helper.assertTrue(crate.getItem(0).getCount() == 64 && rig.crate(rig.ahead).isEmpty(), "Wrong partial delivery");
            helper.assertTrue(ItemStack.matches(rig.port(rig.sorter, Direction.DOWN).extractItem(0, 8, true),
                    parcel.copyWithCount(5)), "Missing stopped parcel");
            helper.assertTrue(input.insertItem(0, parcel, false).getCount() == 12, "Detached port took stock");
            rig.reload(rig.sorter);
            crate.removeItem(0, 5);
        }).thenExecuteAfter(16, () -> {
            helper.assertTrue(rig.gate().cargo().isEmpty() && crate.getItem(0).getCount() == 64, "Did not resume on space");
            helper.assertTrue(rig.port(rig.sorter, Direction.SOUTH).insertItem(0,
                    new ItemStack(Items.IRON_INGOT), false).isEmpty(), "Gate did not reopen");
        }).thenExecuteAfter(15, () -> {
            helper.assertTrue(ItemStack.matches(rig.crate(rig.ahead).getItem(0), new ItemStack(Items.IRON_INGOT)),
                    "The plain variant should go straight");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig")
    public static void crateReserveHopperAndTwoViewers(GameTestHelper helper) {
        var rig = new Line(helper);
        var crate = rig.crate(rig.right);
        var stock = new ItemStack(Items.COPPER_INGOT, 3);
        crate.setItem(0, stock.copy());
        rig.toggle(rig.right);
        var stale = crate.createMenu(1, rig.player.getInventory(), rig.player);
        rig.reload(rig.right);
        helper.assertFalse(stale.stillValid(rig.player), "Detached crate still open");
        var output = rig.port(rig.right, Direction.EAST);
        helper.assertTrue(output.extractItem(0, 64, true).getCount() == 2 && output.getStackInSlot(0).getCount() == 3,
                "Simulated reserve extraction changed stock");
        rig.level.setBlockAndUpdate(rig.right.below(), Blocks.HOPPER.defaultBlockState());
        helper.startSequence().thenExecuteAfter(32, () -> {
            var second = rig.operator();
            var live = rig.crate(rig.right);
            var firstView = live.createMenu(2, rig.player.getInventory(), rig.player);
            var secondView = live.createMenu(3, second.getInventory(), second);
            helper.assertTrue(output.extractItem(0, 1, false).isEmpty() && live.getItem(0).getCount() == 1,
                    "Hopper or port bypassed Keep One");
            helper.assertTrue(ItemStack.matches(firstView.quickMoveStack(rig.player, 0), stock.copyWithCount(1))
                    && secondView.quickMoveStack(second, 0).isEmpty(), "Two players collected the same item");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig")
    public static void pausedGateReturnsOnlyItsRealCargo(GameTestHelper helper) {
        var rig = new Line(helper);
        rig.gate().use(rig.player, new ItemStack(Items.DIAMOND));
        rig.port(rig.sorter, Direction.UP).insertItem(0, new ItemStack(Items.COAL, 7), false);
        rig.level.setBlockAndUpdate(rig.sorter.above(), Blocks.STONE.defaultBlockState());
        helper.assertFalse(LoadedBlocks.hasNeighborSignal(rig.level, rig.sorter), "Stone powered the gate by itself");
        rig.level.setBlockAndUpdate(rig.sorter.above(2), Blocks.LEVER.defaultBlockState()
                .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR).setValue(BlockStateProperties.POWERED, true));
        helper.assertTrue(LoadedBlocks.hasNeighborSignal(rig.level, rig.sorter), "Missed strong power through stone");
        helper.startSequence().thenExecuteAfter(20, () -> {
            helper.assertTrue(rig.gate().cargo().getCount() == 7, "Paused gate moved");
            rig.reload(rig.sorter);
            rig.level.destroyBlock(rig.sorter, false);
            var drops = rig.level.getEntitiesOfClass(ItemEntity.class, new AABB(rig.sorter).inflate(1));
            helper.assertTrue(drops.size() == 1 && ItemStack.matches(drops.getFirst().getItem(), new ItemStack(Items.COAL, 7)),
                    "Gate duplicated its sample or lost cargo");
        }).thenSucceed();
    }

    // Both feeders offer one parcel every 12 ticks. Their ten ticks of travel and
    // the blocked lane's four-tick retries coincide at every admission opportunity.
    @GameTest(template = "steam_works_rig", timeoutTicks = 310)
    public static void simultaneousFeedersShareTheMerge(GameTestHelper h) {
        var level = h.getLevel();
        var junction = h.absolutePos(new BlockPos(4, 2, 4));
        var back = junction.south();
        var side = junction.west();
        var belt = Handling.BELT_CONVEYOR.get().defaultBlockState();
        level.setBlockAndUpdate(back, belt);
        level.setBlockAndUpdate(side, belt.setValue(HandlingBlock.FACING, Direction.EAST));
        level.setBlockAndUpdate(junction, belt);
        level.setBlockAndUpdate(junction.north(), Handling.BUFFER_CRATE.get().defaultBlockState());
        var a = level.getCapability(Capabilities.ItemHandler.BLOCK, back, Direction.UP);
        var b = level.getCapability(Capabilities.ItemHandler.BLOCK, side, Direction.UP);
        var crate = (BufferCrateEntity) level.getBlockEntity(junction.north());
        var trace = new StringBuilder();
        int[] delivered = {0, 0};
        for (int t = 1; t <= 277; t += 12) {
            h.runAfterDelay(t, () -> {
                a.insertItem(0, new ItemStack(Items.IRON_INGOT), false);
                b.insertItem(0, new ItemStack(Items.COPPER_INGOT), false);
            });
            h.runAfterDelay(t+11, () -> {
                var p = ((ConveyorEntity) level.getBlockEntity(junction)).cargo();
                trace.append(p.is(Items.IRON_INGOT) ? 'A' : p.is(Items.COPPER_INGOT) ? 'B' : '-');
            });
        }
        h.runAfterDelay(300, () -> {
            delivered[0] = crate.countItem(Items.IRON_INGOT);
            delivered[1] = crate.countItem(Items.COPPER_INGOT);
            System.out.println("MERGE " + trace + " " + delivered[0] + "/" + delivered[1]);
            h.assertTrue(delivered[0]+delivered[1] >= 22 && Math.abs(delivered[0]-delivered[1]) <= 1
                    && !trace.toString().contains("AA") && !trace.toString().contains("BB"), "Merge " + trace);
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 112)
    public static void rotatedRodsAndAxlesIntoBenchAndCrate(GameTestHelper h) {
        var level = h.getLevel();
        int index = 0;
        for (var forward : Direction.Plane.HORIZONTAL) {
            var gate = h.absolutePos(new BlockPos(3+index%2*6, 2, 3+index/2*6));
            index++;
            var belt = gate.relative(forward.getOpposite());
            var bench = gate.relative(forward.getClockWise());
            var crate = gate.relative(forward);
            var lathe = belt.relative(forward.getOpposite());
            level.setBlockAndUpdate(gate, Handling.FILTER_GATE.get().defaultBlockState().setValue(HandlingBlock.FACING,forward));
            level.setBlockAndUpdate(belt, Handling.BELT_CONVEYOR.get().defaultBlockState().setValue(HandlingBlock.FACING,forward));
            level.setBlockAndUpdate(bench, FoundryMachines.ASSEMBLY_BENCH.get().defaultBlockState()
                    .setValue(HandlingBlock.FACING,forward.getOpposite()));
            level.setBlockAndUpdate(lathe, FoundryMachines.POWER_LATHE.get().defaultBlockState()
                    .setValue(HandlingBlock.FACING,forward.getOpposite()));
            level.setBlockAndUpdate(crate, Handling.BUFFER_CRATE.get().defaultBlockState());
            var op = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            var sorter = (ConveyorEntity)level.getBlockEntity(gate);
            var in = level.getCapability(Capabilities.ItemHandler.BLOCK,belt,Direction.UP);
            var rods = FoundryMaterials.STEEL_ROD.toStack(4);
            var named = rods.copyWithCount(3);
            named.set(DataComponents.CUSTOM_NAME,Component.literal("Heat 14"));
            var axle = FoundryMaterials.DRIVEN_AXLE.toStack();
            var arm = level.getCapability(Capabilities.ItemHandler.BLOCK,bench,forward.getCounterClockWise());
            var out = (BufferCrateEntity)level.getBlockEntity(crate);
            h.assertTrue(sorter.flow() == ConveyorEntity.Flow.UNSET
                    && sorter.port(Direction.UP).insertItem(0,rods,false).getCount()==4
                    && sorter.port(forward)==null && sorter.port(forward.getClockWise())==null, "Unset / exits");
            sorter.use(op,rods);
            h.assertTrue(in.insertItem(0,rods,false).isEmpty() && rods.getCount()==4, "Sample consumed");
            h.runAfterDelay(14, () -> {
                h.assertTrue(sorter.turns() && sorter.exit()==forward.getClockWise()
                        && level.getBlockState(gate).getAnalogOutputSignal(level,gate)==15,"Direction "+forward);
                sorter.use(op,axle);
                h.assertTrue(sorter.sample().is(rods.getItem()), "Changed occupied sample");
            });
            h.runAfterDelay(25, () -> h.assertTrue(in.insertItem(0,named,false).isEmpty(),"Named input"));
            h.runAfterDelay(50, () -> h.assertTrue(in.insertItem(0,axle,false).isEmpty(),"Axle input"));
            h.runAfterDelay(80, () -> {
                h.assertTrue(ItemStack.matches(arm.getStackInSlot(0),rods)
                        && ItemStack.matches(out.getItem(0),named) && ItemStack.matches(out.getItem(1),axle)
                        && sorter.cargo().isEmpty() && in.getStackInSlot(0).isEmpty()
                        && level.getBlockState(gate).getAnalogOutputSignal(level,gate)==0,"Conservation "+forward);
                var local = HandlingBlock.totals(level,gate);
                h.assertTrue(local.equals(new HandlingBlock.Totals(1,0,2,18)),"Totals "+local);
                level.removeBlock(bench,false);
                h.assertTrue(HandlingBlock.totals(level,gate).equals(new HandlingBlock.Totals(0,0,2,18)),"Ghost neighbor");
            });
        }
        h.runAfterDelay(86,h::succeed);
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 100)
    public static void jamHintsHandAndHopperRecovery(GameTestHelper h) {
        var rig = new Line(h);
        var gate = rig.gate();
        var level = rig.level;
        var pos = rig.sorter;
        var out = rig.crate(rig.ahead);
        var axle = FoundryMaterials.DRIVEN_AXLE.toStack(7);
        gate.use(rig.player, FoundryMaterials.STEEL_ROD.toStack());
        for (int i=0; i<18; i++) out.setItem(i,new ItemStack(Items.STONE,64));
        h.assertTrue(rig.port(pos,Direction.UP).insertItem(0,axle,false).isEmpty(),"Straight input");
        h.runAfterDelay(15, () -> {
            h.assertTrue(gate.flow()==ConveyorEntity.Flow.FULL && !gate.turns() && rig.crate(rig.right).isEmpty(),
                    "Spilled into matching lane");
            level.setBlockAndUpdate(rig.ahead,Blocks.STONE.defaultBlockState());
        });
        h.runAfterDelay(23, () -> {
            h.assertTrue(gate.flow()==ConveyorEntity.Flow.MISSING,"Missing connection");
            level.setBlockAndUpdate(rig.ahead,FoundryMachines.ASSEMBLY_BENCH.get().defaultBlockState()
                    .setValue(HandlingBlock.FACING,Direction.SOUTH));
        });
        h.runAfterDelay(31, () -> {
            h.assertTrue(gate.flow()==ConveyorEntity.Flow.REJECTED && gate.cargo().getCount()==7,"Wrong ingredient");
            level.setBlockAndUpdate(pos.below(),Blocks.HOPPER.defaultBlockState());
        });
        h.runAfterDelay(45, () -> {
            var hopper=(HopperBlockEntity)level.getBlockEntity(pos.below());
            int count=hopper.countItem(axle.getItem());
            h.assertTrue(count>0 && gate.cargo().getCount()+count==7,"Hopper transfer");
            rig.toggle(pos);
            h.assertTrue(rig.player.getInventory().countItem(axle.getItem())+count==7 && gate.cargo().isEmpty()
                    && !gate.sample().isEmpty(),"Manual recovery");
            rig.toggle(pos);
            h.assertTrue(gate.sample().isEmpty() && gate.flow()==ConveyorEntity.Flow.UNSET,"Clear empty sample");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig")
    public static void reservedPairAndFullSignalAreIndependent(GameTestHelper h) {
        var rig = new Line(h);
        var pos = rig.ahead;
        var crate = rig.crate(pos);
        for (int i=0; i<18; i++) crate.setItem(i,new ItemStack(Items.STONE,64));
        rig.toggle(pos);
        var state = rig.level.getBlockState(pos);
        h.assertTrue(state.getValue(HandlingBlock.LIT) && state.getValue(HandlingBlock.RESERVED),"Full reserved crate");
        for (int i=2; i<18; i++) crate.removeItem(i,64);
        crate.setChanged();
        rig.reload(pos);
        var port = rig.port(pos,Direction.UP);
        for (int i=0; i<2; i++)
            h.assertTrue(port.extractItem(i,64,false).getCount()==63 && port.extractItem(i,1,false).isEmpty(),"Reserve bypass");
        state = rig.level.getBlockState(pos);
        h.assertTrue(rig.crate(pos).countItem(Items.STONE)==2 && state.getValue(HandlingBlock.RESERVED)
                && !state.getValue(HandlingBlock.LIT),"Wrong reserve or full lamp");
        rig.toggle(pos);
        h.assertTrue(port.extractItem(0,64,false).getCount()==1 && port.extractItem(1,64,false).getCount()==1,"Release");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void coldEdgeDoesNotLoadAReceiver(GameTestHelper h) {
        var level = h.getLevel();
        var start = h.absolutePos(new BlockPos(1,1,1));
        var edge = start.east(15-(start.getX()&15));
        for (int i=0; i<128 && LoadedBlocks.loadedState(level,edge.east())!=null; i++) edge=edge.east(16);
        h.assertTrue(LoadedBlocks.loadedState(level,edge)!=null && LoadedBlocks.loadedState(level,edge.east())==null,"Boundary");
        // Probe from a detached test deck. No world changes outside the fixture.
        var belt = new ConveyorEntity(edge, Handling.BELT_CONVEYOR.get().defaultBlockState()
                .setValue(HandlingBlock.FACING,Direction.EAST));
        var tag = belt.saveWithoutMetadata(level.registryAccess());
        tag.put("Cargo",FoundryMaterials.STEEL_ROD.toStack(3).save(level.registryAccess()));
        tag.putInt("Travel",5);
        belt.loadWithComponents(tag,level.registryAccess());
        belt.setLevel(level);
        belt.run(level);
        h.assertTrue(belt.flow()==ConveyorEntity.Flow.UNLOADED && belt.cargo().getCount()==3
                && belt.fraction(0)==.5F && LoadedBlocks.loadedState(level,edge.east())==null,"Cold probe");
        h.succeed();
    }

    private static final Map<BlockPos,IItemHandler> ENDPOINTS = new HashMap<>();

    @SubscribeEvent public static void fixtures(RegisterCapabilitiesEvent event) {
        event.registerBlock(Capabilities.ItemHandler.BLOCK,
                (level,pos,state,entity,side) -> ENDPOINTS.get(pos), Blocks.GOLD_BLOCK);
    }

    @GameTest(template = "steam_works_rig")
    public static void callbackRemovalDropsOnlyTheUnacceptedRemainder(GameTestHelper h) {
        var rig = new Line(h);
        var level = rig.level;
        var port = rig.port(rig.sorter, Direction.DOWN);
        var input = rig.port(rig.sorter, Direction.UP);
        var rods = FoundryMaterials.STEEL_ROD.toStack(8);
        var target = new ItemStackHandler() {
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (simulate) return ItemStack.EMPTY;
                h.assertTrue(port.extractItem(0,8,false).isEmpty()
                        && input.insertItem(0,rods,false).getCount()==8, "Re-entered a transfer");
                super.insertItem(0,stack.copyWithCount(3),false);
                level.destroyBlock(rig.sorter,false);
                return stack.copyWithCount(stack.getCount()-3);
            }
        };
        rig.gate().use(rig.player,rods);
        ENDPOINTS.put(rig.right,target);
        try {
            level.setBlockAndUpdate(rig.right,Blocks.GOLD_BLOCK.defaultBlockState());
            h.assertTrue(input.insertItem(0,rods,false).isEmpty(),"Feed");
            var gate = rig.gate();
            for (int i=0; i<10; i++) gate.run(level);
            var drops = level.getEntitiesOfClass(ItemEntity.class,new AABB(rig.sorter).inflate(1));
            h.assertTrue(gate.isRemoved() && target.getStackInSlot(0).getCount()==3 && drops.size()==1
                    && ItemStack.matches(drops.getFirst().getItem(),rods.copyWithCount(5))
                    && gate.cargo().isEmpty() && port.extractItem(0,8,false).isEmpty(),"Aliased cargo or sample");
        } finally {
            ENDPOINTS.remove(rig.right);
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig")
    public static void pullSimulationCannotExtractIntoADetachedDeck(GameTestHelper h) {
        var rig = new Line(h);
        var level = rig.level;
        var rear = rig.belt.south();
        var source = new ItemStackHandler() {
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (simulate) level.destroyBlock(rig.belt,false);
                return super.extractItem(slot,amount,simulate);
            }
        };
        source.setStackInSlot(0,FoundryMaterials.STEEL_ROD.toStack(4));
        ENDPOINTS.put(rear,source);
        try {
            level.setBlockAndUpdate(rear,Blocks.GOLD_BLOCK.defaultBlockState());
            var belt=(ConveyorEntity)level.getBlockEntity(rig.belt);
            for (int i=0; i<9; i++) belt.run(level);
            h.assertTrue(belt.isRemoved() && source.getStackInSlot(0).getCount()==4 && belt.cargo().isEmpty(),
                    "Pulled after simulation removed deck");
        } finally {
            ENDPOINTS.remove(rear);
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig")
    public static void twentySevenSlotWindowReachesLastSlot(GameTestHelper h) {
        var rig = new Line(h);
        int[] attempts = {0};
        var target = new ItemStackHandler(55) {
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (simulate) attempts[0]++;
                return slot==54 ? super.insertItem(slot,stack,simulate) : stack;
            }
        };
        ENDPOINTS.put(rig.right,target);
        try {
            rig.level.setBlockAndUpdate(rig.right,Blocks.GOLD_BLOCK.defaultBlockState());
            var rods = FoundryMaterials.STEEL_ROD.toStack(4);
            var gate = rig.gate();
            gate.use(rig.player,rods);
            rig.port(rig.sorter,Direction.UP).insertItem(0,rods,false);
            for (int i=0; i<10; i++) gate.run(rig.level);
            h.assertTrue(attempts[0]==27 && gate.flow()==ConveyorEntity.Flow.CHECKING,"Premature refusal");
            for (int i=0; i<4; i++) gate.run(rig.level);
            h.assertTrue(attempts[0]==54,"Lost cursor");
            for (int i=0; i<4; i++) gate.run(rig.level);
            h.assertTrue(attempts[0]==55 && gate.cargo().isEmpty()
                    && ItemStack.matches(rods,target.getStackInSlot(54)),"Window lost parcel");
        } finally {
            ENDPOINTS.remove(rig.right);
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 184)
    public static void cuttingIntoAJammedFrameLine(GameTestHelper h) {
        var rig = new Line(h);
        var level = rig.level;
        var lathe = rig.belt.south();
        level.setBlockAndUpdate(lathe, FoundryMachines.POWER_LATHE.get().defaultBlockState()
                .setValue(HandlingBlock.FACING,Direction.SOUTH));
        level.setBlockAndUpdate(rig.right, FoundryMachines.ASSEMBLY_BENCH.get().defaultBlockState());
        var line = rig.port(rig.right,Direction.WEST);
        var turn = level.getCapability(Capabilities.EnergyStorage.BLOCK,lathe,Direction.UP);
        var fit = level.getCapability(Capabilities.EnergyStorage.BLOCK,rig.right,Direction.UP);
        rig.gate().use(rig.player,FoundryMaterials.STEEL_ROD.toStack());
        h.assertTrue(line.insertItem(0, FoundryMaterials.STEEL_ROD.toStack(64),false).isEmpty()
                && rig.port(lathe,Direction.UP).insertItem(0,FoundryMaterials.STEEL_INGOT.toStack(),false).isEmpty(),
                "Preload");
        int[] paid = {0};
        for (int t=1; t<=40; t++) h.runAfterDelay(t, () -> paid[0]+=turn.receiveEnergy(48,false));
        h.runAfterDelay(86, () -> {
            var gate = rig.gate();
            h.assertTrue(gate.turns() && gate.flow()==ConveyorEntity.Flow.FULL && gate.cargo().getCount()==2
                    && rig.crate(rig.ahead).isEmpty() && paid[0]==1920,"Spill or extra payment");
            h.assertTrue(line.insertItem(1,exora.materials.WorkshopMaterials.IRON_PRESSED_PLATE.toStack(2),false)
                    .isEmpty(),"Plates");
        });
        for (int t=87; t<=146; t++) h.runAfterDelay(t, () -> paid[0]+=fit.receiveEnergy(48,false));
        h.runAfterDelay(165, () -> {
            var out = rig.port(rig.right,Direction.DOWN);
            h.assertTrue(ItemStack.matches(out.extractItem(0,8,false),FoundryMaterials.STEEL_FRAME.toStack())
                    && out.getStackInSlot(0).isEmpty() && line.getStackInSlot(0).getCount()==62
                    && rig.gate().cargo().isEmpty() && rig.crate(rig.ahead).isEmpty() && paid[0]==4800
                    && HandlingBlock.totals(level,rig.sorter).batches()==1,"Unbalanced cut, turn or assembly");
            h.succeed();
        });
    }

    private static final class Line {
        final ServerLevel level;
        final BlockPos sorter, belt, ahead, right;
        final FakePlayer player;

        Line(GameTestHelper helper) {
            level = helper.getLevel();
            sorter = helper.absolutePos(new BlockPos(2, 2, 2));
            belt = sorter.south();
            ahead = sorter.north();
            right = sorter.east();
            player = operator();
            level.setBlockAndUpdate(sorter, Handling.FILTER_GATE.get().defaultBlockState());
            level.setBlockAndUpdate(belt, Handling.BELT_CONVEYOR.get().defaultBlockState());
            level.setBlockAndUpdate(ahead, Handling.BUFFER_CRATE.get().defaultBlockState());
            level.setBlockAndUpdate(right, Handling.BUFFER_CRATE.get().defaultBlockState());
        }

        FakePlayer operator() {
            var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "Handler"));
            player.setPos(Vec3.atCenterOf(sorter));
            return player;
        }

        void toggle(BlockPos pos) {
            player.setShiftKeyDown(true);
            var state = level.getBlockState(pos);
            ((HandlingBlock) state.getBlock()).useWithoutItem(state, level, pos, player,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            player.setShiftKeyDown(false);
        }

        ConveyorEntity gate() { return (ConveyorEntity) level.getBlockEntity(sorter); }
        BufferCrateEntity crate(BlockPos pos) { return (BufferCrateEntity) level.getBlockEntity(pos); }
        IItemHandler port(BlockPos pos, Direction side) {
            return level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
        }
        void reload(BlockPos pos) {
            var tag = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess()));
        }
    }
}
