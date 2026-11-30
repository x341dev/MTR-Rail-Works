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

    protected ItemRailPairBase(ItemSettings itemSettings) {
        super(itemSettings);
    }

    protected abstract void sendBuild(ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair1Path, BlockPos pair1Start, BlockPos pair1End, @Nullable ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair2Path, @Nullable BlockPos pair2Start, @Nullable BlockPos pair2End);

    @Override
    protected void onNodeClick(ItemUsageContext context, BlockPos clicked) {
        final CompoundTag tag = context.getStack().getOrCreateTag();
        final int stage = tag.getInt(TAG_CLICK_STAGE);
        switch (stage) {
            case 0:
                tag.putLong(TAG_PAIR1_START, clicked.asLong());
                tag.putInt(TAG_CLICK_STAGE, 1);
                debugLog("click at " + clicked + " (stage 0->1): pair1Start set");
                break;
            case 1:
                tag.putLong(TAG_PAIR2_START, clicked.asLong());
                tag.putInt(TAG_CLICK_STAGE, 2);
                debugLog("click at " + clicked + " (stage 1->2): pair2Start set");
                break;
            case 2: {
                final BlockPos pair1Start = BlockPos.fromLong(tag.getLong(TAG_PAIR1_START));
                final ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> path = RailPathFinder.findPath(pair1Start, clicked);
                if (path == null) {
                    debugLog("click at " + clicked + " (stage 2): no path from pair1Start=" + pair1Start + " -> rail not found, staying at stage 2");
                    RailWorkerClientHelper.showRailNotFound();
                    return;
                }
                tag.putLong(TAG_PAIR1_END, clicked.asLong());
                tag.putInt(TAG_CLICK_STAGE, 3);
                debugLog("click at " + clicked + " (stage 2->3): pair1End set, pair1 has " + path.size() + " segments");
                break;
            }
            case 3: {
                final BlockPos pair2Start = BlockPos.fromLong(tag.getLong(TAG_PAIR2_START));
                final ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair2Path = RailPathFinder.findPath(pair2Start, clicked);
                if (pair2Path == null) {
                    debugLog("click at " + clicked + " (stage 3): no path from pair2Start=" + pair2Start + " -> rail not found, staying at stage 3");
                    RailWorkerClientHelper.showRailNotFound();
                    return;
                }
                final BlockPos pair1Start = BlockPos.fromLong(tag.getLong(TAG_PAIR1_START));
                final BlockPos pair1End = BlockPos.fromLong(tag.getLong(TAG_PAIR1_END));
                final ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> pair1Path = RailPathFinder.findPath(pair1Start, pair1End);
                if (pair1Path == null) {
                    debugLog("click at " + clicked + " (stage 3): pair1 (" + pair1Start + "->" + pair1End + ") no longer connects -> rail not found, staying at stage 3");
                    RailWorkerClientHelper.showRailNotFound();
                    return;
                }
                debugLog("click at " + clicked + " (stage 3): connects to pair2Start=" + pair2Start + " (" + pair2Path.size() + " segments) -> sending 2-pair build");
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
        final CompoundTag tag = context.getStack().getOrCreateTag();
        if (tag.getInt(TAG_CLICK_STAGE) != 1) {
            onNodeClick(context, clicked);
            return;
        }
        final BlockPos pair1Start = BlockPos.fromLong(tag.getLong(TAG_PAIR1_START));
        final ObjectArrayList<ObjectObjectImmutablePair<BlockPos, BlockPos>> path = RailPathFinder.findPath(pair1Start, clicked);
        if (path == null) {
            debugLog("sneak-click at " + clicked + " (stage 1): no path from pair1Start=" + pair1Start + " -> rail not found");
            RailWorkerClientHelper.showRailNotFound();
            return;
        }
        debugLog("sneak-click at " + clicked + " (stage 1): building single pair, " + path.size() + " segments");
        sendBuild(path, pair1Start, clicked, null, null, null);
        resetClickState(tag);
    }

    protected static void debugLog(String message) {
        if (dev.x341.mrw.mod.MrwDebug.isEnabled()) {
            dev.x341.mrw.mod.Init.LOGGER.info("[MRW debug] ItemRailPairBase: {}", message);
        }
    }

    protected static void resetClickState(CompoundTag tag) {
        tag.remove(TAG_CLICK_STAGE);
        tag.remove(TAG_PAIR1_START);
        tag.remove(TAG_PAIR1_END);
        tag.remove(TAG_PAIR2_START);
    }

    public static float getTextureIndex(CompoundTag tag) {
        final int stage = tag.getInt(TAG_CLICK_STAGE);
        return stage >= 2 ? 1.0f : stage >= 1 ? 0.5f : 0.0f;
    }
}
