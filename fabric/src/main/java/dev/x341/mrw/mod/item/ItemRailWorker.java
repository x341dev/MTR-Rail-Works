package dev.x341.mrw.mod.item;

import dev.x341.mrw.mod.client.RailWorkerClientHelper;
import dev.x341.mrw.mod.data.RailWorkerMode;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.TextHelper;

import javax.annotation.Nullable;
import java.util.List;

public class ItemRailWorker extends ItemRailPairBase {

	public static final String TAG_MODE = "mrw_mode";
	public static final String TAG_REPLACE = "mrw_replace";
	public static final String TAG_WIDTH = "mrw_width";
	public static final String TAG_HEIGHT = "mrw_height";
	public static final String TAG_FLOOR_BLOCK = "mrw_floor_block";
	public static final String TAG_WALL_BLOCK = "mrw_wall_block";
	public static final String TAG_TARGET_SLOT = "mrw_target_slot";

	public static final int TARGET_FLOOR = 0;
	public static final int TARGET_WALL = 1;

	public static final int DEFAULT_WIDTH = 3;
	public static final int DEFAULT_HEIGHT = 1;

	public ItemRailWorker(ItemSettings itemSettings) {
		super(itemSettings);
	}

	@Override
	public void useWithoutResult(World world, PlayerEntity playerEntity, Hand hand) {
		if (!playerEntity.isSneaking() || playerEntity.raycast(5, 1, false).getType() != HitResultType.MISS) {
			return;
		}
		if (world.isClient()) {
			resetClickState(playerEntity.getStackInHand(hand).getOrCreateTag());
			RailWorkerClientHelper.openConfigScreen(playerEntity.getStackInHand(hand));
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

		final int mode = tag.getInt(TAG_MODE);
		tooltip.add(TextHelper.translatable("tooltip.mrw.rail_worker_mode",
				TextHelper.translatable(RailWorkerMode.hasBridge(mode) ? "tooltip.mrw.rail_worker_mode_on" : "tooltip.mrw.rail_worker_mode_off").getString(),
				TextHelper.translatable(RailWorkerMode.hasTunnel(mode) ? "tooltip.mrw.rail_worker_mode_on" : "tooltip.mrw.rail_worker_mode_off").getString()
		).formatted(TextFormatting.GRAY));
		tooltip.add(TextHelper.translatable("tooltip.mrw.rail_worker_walls", TextHelper.translatable(
				RailWorkerMode.hasWallsOnly(mode) ? "tooltip.mrw.rail_worker_walls_only" :
						RailWorkerMode.hasWallsCeiling(mode) ? "tooltip.mrw.rail_worker_walls_ceiling" : "tooltip.mrw.rail_worker_walls_none"
		).getString()).formatted(TextFormatting.GRAY));
		tooltip.add(TextHelper.translatable("tooltip.mrw.rail_worker_size", getWidth(tag), getHeight(tag)).formatted(TextFormatting.GRAY));
		tooltip.add(TextHelper.translatable("tooltip.mrw.rail_worker_hint_save").formatted(TextFormatting.GRAY).formatted(TextFormatting.ITALIC));
		tooltip.add(TextHelper.translatable("tooltip.mrw.rail_pair_hint_click").formatted(TextFormatting.GRAY).formatted(TextFormatting.ITALIC));
		tooltip.add(TextHelper.translatable("tooltip.mrw.rail_pair_hint_build").formatted(TextFormatting.GRAY).formatted(TextFormatting.ITALIC));
		tooltip.add(TextHelper.translatable("tooltip.mrw.rail_worker_hint_scroll").formatted(TextFormatting.GRAY).formatted(TextFormatting.ITALIC));
		tooltip.add(TextHelper.translatable("tooltip.mrw.rail_worker_hint_configure", org.mtr.mod.InitClient.getShiftText()).formatted(TextFormatting.GRAY).formatted(TextFormatting.ITALIC));
	}

	@Override
	protected void saveOrClearBlock(ItemUsageContext context, PlayerEntity player) {
		final BlockPos blockPos = context.getBlockPos();
		final CompoundTag itemTag = context.getStack().getOrCreateTag();
		final BlockState clickedState = context.getWorld().getBlockState(blockPos);

		final CompoundTag tag = itemTag;
		final int targetSlot = tag.getInt(TAG_TARGET_SLOT);
		final String tagKey = targetSlot == TARGET_WALL ? TAG_WALL_BLOCK : TAG_FLOOR_BLOCK;
		final int clickedRawId = Block.getRawIdFromState(clickedState);
		final String targetNameKey = targetSlot == TARGET_WALL ? "tooltip.mrw.rail_worker_target_wall" : "tooltip.mrw.rail_worker_target_floor";

		if (tag.contains(tagKey) && tag.getInt(tagKey) == clickedRawId) {
			tag.remove(tagKey);
			player.sendMessage(new Text(TextHelper.translatable("tooltip.mrw.rail_worker_block_cleared", TextHelper.translatable(targetNameKey).getString()).data), true);
		} else {
			tag.putInt(tagKey, clickedRawId);
			player.sendMessage(new Text(TextHelper.translatable("tooltip.mrw.rail_worker_block_saved", TextHelper.translatable(targetNameKey).getString(), TextHelper.translatable(clickedState.getBlock().getTranslationKey()).getString()).data), true);
		}
	}

	@Override
	protected void sendBuild(ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair1Path, BlockPos pair1Start, BlockPos pair1End, @Nullable ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair2Path, @Nullable BlockPos pair2Start, @Nullable BlockPos pair2End) {
		if (pair2Path == null) {
			RailWorkerClientHelper.sendBuildPacket(pair1Path, pair1Start, pair1End);
		} else {
			RailWorkerClientHelper.sendBuildPacket(pair1Path, pair1Start, pair1End, pair2Path, pair2Start, pair2End);
		}
	}

	public static int getWidth(CompoundTag tag) {
		return tag.contains(TAG_WIDTH) ? tag.getInt(TAG_WIDTH) : DEFAULT_WIDTH;
	}

	public static int getHeight(CompoundTag tag) {
		return tag.contains(TAG_HEIGHT) ? tag.getInt(TAG_HEIGHT) : DEFAULT_HEIGHT;
	}

	@Nullable
	public static BlockState getFloorState(CompoundTag tag) {
		return tag.contains(TAG_FLOOR_BLOCK) ? Block.getStateFromRawId(tag.getInt(TAG_FLOOR_BLOCK)) : null;
	}

	@Nullable
	public static BlockState getWallState(CompoundTag tag) {
		return tag.contains(TAG_WALL_BLOCK) ? Block.getStateFromRawId(tag.getInt(TAG_WALL_BLOCK)) : null;
	}
}
