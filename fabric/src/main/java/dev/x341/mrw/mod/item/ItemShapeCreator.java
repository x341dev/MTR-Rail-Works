package dev.x341.mrw.mod.item;

import dev.x341.mrw.mod.client.RailWorkerClientHelper;
import dev.x341.mrw.mod.client.ShapeDesignerClientHelper;
import dev.x341.mrw.mod.data.ShapeProfile;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.TextHelper;

import javax.annotation.Nullable;
import java.util.List;

public class ItemShapeCreator extends ItemRailPairBase {

    public ItemShapeCreator(ItemSettings itemSettings) {
        super(itemSettings);
    }

    @Override
    public void useWithoutResult(World world, PlayerEntity playerEntity, Hand hand) {
        if (!playerEntity.isSneaking() || playerEntity.raycast(5, 1, false).getType() != HitResultType.MISS) {
            return;
        }
        if (world.isClient()) {
            final ItemStack stack = playerEntity.getStackInHand(hand);
            resetClickState(stack.getOrCreateTag());
            ShapeDesignerClientHelper.openScreen(stack);
        }
    }

    @Override
    public void addTooltips(ItemStack stack, @Nullable World world, List<MutableText> tooltip, TooltipContext options) {
        final CompoundTag tag = stack.getOrCreateTag();
        if (tag.contains(TAG_PAIR1_START)) {
            tooltip.add(TextHelper.translatable("tooltip.mrw.rail_worker_pair1", BlockPos.fromLong(tag.getLong(TAG_PAIR1_START)).toShortString()).formatted(TextFormatting.GOLD));
        }
        if (tag.contains(TAG_PAIR2_START)) {
            tooltip.add(TextHelper.translatable("tooltip.mrw.rail_worker_pair2", BlockPos.fromLong(tag.getLong(TAG_PAIR2_START)).toShortString()).formatted(TextFormatting.GOLD));
        }
        tooltip.add(TextHelper.translatable(ShapeProfile.isPresent(tag) ? "tooltip.mrw.shape_creator_loaded" : "tooltip.mrw.shape_creator_empty").formatted(ShapeProfile.isPresent(tag) ? TextFormatting.GOLD : TextFormatting.GRAY));
        tooltip.add(TextHelper.translatable("tooltip.mrw.shape_creator_hint_design", org.mtr.mod.InitClient.getShiftText()).formatted(TextFormatting.GRAY).formatted(TextFormatting.ITALIC));
        tooltip.add(TextHelper.translatable("tooltip.mrw.rail_pair_hint_click").formatted(TextFormatting.GRAY).formatted(TextFormatting.ITALIC));
        tooltip.add(TextHelper.translatable("tooltip.mrw.rail_pair_hint_build").formatted(TextFormatting.GRAY).formatted(TextFormatting.ITALIC));
    }

    @Override
    protected void saveOrClearBlock(ItemUsageContext context, PlayerEntity player) {
    }

    @Override
    protected void sendBuild(ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair1Path, BlockPos pair1Start, BlockPos pair1End, @Nullable ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair2Path, @Nullable BlockPos pair2Start, @Nullable BlockPos pair2End) {
        if (pair2Path == null) {
            RailWorkerClientHelper.sendBuildPacket(pair1Path, pair1Start, pair1End);
        } else {
            RailWorkerClientHelper.sendBuildPacket(pair1Path, pair1Start, pair1End, pair2Path, pair2Start, pair2End);
        }
    }
}
