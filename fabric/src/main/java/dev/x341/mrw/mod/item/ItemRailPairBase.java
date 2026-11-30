package dev.x341.mrw.mod.item;

import dev.x341.mrw.mod.client.RailPathFinder;
import dev.x341.mrw.mod.client.RailWorkerClientHelper;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.TextHelper;

import javax.annotation.Nullable;

public abstract class ItemRailPairBase extends ItemNodeModifierSelectableBlockBase {

    protected static final String TAG_CLICK_STAGE = "mrw_click_stage";
    protected static final String TAG_PAIR1_START = "mrw_pair1_start";
    protected static final String TAG_PAIR1_END = "mrw_pair1_end";
    protected static final String TAG_PAIR2_START = "mrw_pair2_start";
    protected static final String TAG_PAIR2_END = "mrw_pair2_end";

    protected ItemRailPairBase(ItemSettings itemSettings) {
        super(itemSettings);
    }

    protected abstract void sendBuild(ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair1Path, BlockPos pair1Start, BlockPos pair1End, @Nullable ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair2Path, @Nullable BlockPos pair2Start, @Nullable BlockPos pair2End);

    @Override
    protected void onNodeClick(ItemUsageContext context, BlockPos clicked) {
        final CompoundTag tag = context.getStack().getTag();
        final int stage = tag.getInt(TAG_CLICK_STAGE);
        switch (stage) {
            case 0:
                tag.putLong(TAG_PAIR1_START, clicked.asLong());
                tag.putInt(TAG_CLICK_STAGE, 1);
                break;
            case 1: {
                final BlockPos pair1Start = BlockPos.fromLong(tag.getLong(TAG_PAIR1_START));
                final ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> path = RailPathFinder.findPath(pair1Start, clicked);
                if (path != null) {
                    sendBuild(path, pair1Start, clicked, null, null, null);
                    resetClickState(tag);
                } else {
                    tag.putLong(TAG_PAIR2_START, clicked.asLong());
                    tag.putInt(TAG_CLICK_STAGE, 2);
                }
                break;
            }
            case 2: {
                final BlockPos pair1Start = BlockPos.fromLong(tag.getLong(TAG_PAIR1_START));
                final ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> path = RailPathFinder.findPath(pair1Start, clicked);
                if (path == null) {
                    RailWorkerClientHelper.showRailNotFound();
                    return;
                }
                tag.putLong(TAG_PAIR1_END, clicked.asLong());
                tag.putInt(TAG_CLICK_STAGE, 3);
                break;
            }
            case 3: {
                final BlockPos pair2Start = BlockPos.fromLong(tag.getLong(TAG_PAIR2_START));
                final ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair2Path = RailPathFinder.findPath(pair2Start, clicked);
                if (pair2Path == null) {
                    RailWorkerClientHelper.showRailNotFound();
                    return;
                }
                final BlockPos pair1Start = BlockPos.fromLong(tag.getLong(TAG_PAIR1_START));
                final BlockPos pair1End = BlockPos.fromLong(tag.getLong(TAG_PAIR1_END));
                final ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair1Path = RailPathFinder.findPath(pair1Start, pair1End);
                if (pair1Path == null) {
                    RailWorkerClientHelper.showRailNotFound();
                    return;
                }
                sendBuild(pair1Path, pair1Start, pair1End, pair2Path, pair2Start, clicked);
                resetClickState(tag);
                break;
            }
            default:
                resetClickState(tag);
                break;
        }
    }

    @Override
    protected void onSneakNodeClick(ItemUsageContext context, BlockPos clicked) {
        final CompoundTag tag = context.getStack().getTag();
        final int stage = tag.getInt(TAG_CLICK_STAGE);
        if (stage == 0) {
            onNodeClick(context, clicked);
            return;
        }

        tag.putLong(TAG_PAIR2_START, clicked.asLong());
        tag.putInt(TAG_CLICK_STAGE, 2);

        final PlayerEntity player = context.getPlayer();
        if (player != null) {
            player.sendMessage(new Text(TextHelper.translatable("tooltip.mrw.rail_worker_pair2_forced", clicked.toShortString()).data), true);
        }
    }

    protected static void resetClickState(CompoundTag tag) {
        tag.remove(TAG_PAIR1_START);
        tag.remove(TAG_PAIR1_END);
        tag.remove(TAG_PAIR2_START);
        tag.remove(TAG_PAIR2_END);
    }

    public static float getTextureIndex(CompoundTag tag) {
        final int stage = tag.getInt(TAG_CLICK_STAGE);
        return stage >= 2 ? 1.0f : stage >= 1 ? 0.5f : 0.0f;
    }


}