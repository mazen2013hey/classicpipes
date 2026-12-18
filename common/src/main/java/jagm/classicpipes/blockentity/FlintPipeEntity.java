package jagm.classicpipes.blockentity;

import jagm.classicpipes.ClassicPipes;
import jagm.classicpipes.util.ItemInPipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Item pipe that deploys items like a dispenser would. */
public class FlintPipeEntity extends RoundRobinPipeEntity {

    public FlintPipeEntity(BlockPos pos, BlockState state) {
        super(ClassicPipes.FLINT_PIPE_ENTITY, pos, state);
    }

    @Override
    public void eject(ServerLevel level, BlockPos pos, ItemInPipe item) {
        ItemStack stack = item.getStack();
        Holder<DispenseBehavior> behaviorHolder = stack.get(DataComponents.DISPENSE_BEHAVIOR);

        if (!stack.isItemEnabled(level.enabledFeatures()) || behaviorHolder == null) {
            // Eject normally if the item has no special dispense behavior.
            super.eject(level, pos, item);
        } else {
            // Create a fake dispenser block entity so its block source can be passed to the dispense method.
            BlockState state = Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, item.getTargetDirection());
            DispenserBlockEntity fakeDispenser = new DispenserBlockEntity(pos, state);
            BlockSource blockSource = new BlockSource(level, pos, state, fakeDispenser);

            // Dispense the item using the 26.4 data-driven dispense behavior.
            ItemStack leftover = behaviorHolder.value().dispense(blockSource, stack);
            if (!leftover.isEmpty()) {
                item.setStack(leftover);
                item.setTargetDirection(item.getFromDirection());
                item.setEjecting(false);
                this.queued.add(item);
            }
        }
    }

}
