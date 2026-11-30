package dev.x341.mrw.mod.packet;

import dev.x341.mrw.mod.item.ItemShapeCreator;
import dev.x341.mrw.mod.data.ShapeBlocks;
import dev.x341.mrw.mod.data.ShapeProfile;
import org.mtr.mapping.holder.CompoundTag;
import org.mtr.mapping.holder.ItemStack;
import org.mtr.mapping.holder.MinecraftServer;
import org.mtr.mapping.holder.ServerPlayerEntity;
import org.mtr.mapping.registry.PacketHandler;
import org.mtr.mapping.tool.PacketBufferReceiver;
import org.mtr.mapping.tool.PacketBufferSender;

public final class PacketUpdateShapeDesigner extends PacketHandler {

    private final String palette;
    private final String cells;

    public PacketUpdateShapeDesigner(PacketBufferReceiver packetBufferReceiver) {
        palette = packetBufferReceiver.readString();
        cells = packetBufferReceiver.readString();
    }

    public PacketUpdateShapeDesigner(ShapeProfile profile) {
        palette = String.join("|", profile.getPalette());
        final StringBuilder stringBuilder = new StringBuilder();
        for (int row = 0; row < ShapeProfile.SIZE; row++) {
            for (int column = 0; column < ShapeProfile.SIZE; column++) {
                final byte cell = profile.getCell(column, row);
                stringBuilder.append(cell == ShapeProfile.EMPTY ? '-' : Character.forDigit(cell, 16));
            }
        }
        cells = stringBuilder.toString();
    }

    @Override
    public void write(PacketBufferSender packetBufferSender) {
        packetBufferSender.writeString(palette);
        packetBufferSender.writeString(cells);
    }

    @Override
    public void runServer(MinecraftServer minecraftServer, ServerPlayerEntity serverPlayerEntity) {
        final ItemStack itemStack = serverPlayerEntity.getMainHandStack();
        if (!(itemStack.getItem().data instanceof ItemShapeCreator) || cells.length() != ShapeProfile.SIZE * ShapeProfile.SIZE) {
            return;
        }

        final ShapeProfile profile = new ShapeProfile();
        if (!palette.isEmpty()) {
            for (final String rawId : palette.split("\\|")) {
                final String id = ShapeBlocks.normalizeEntry(rawId);
                if (id == null || ShapeBlocks.toState(id) == null || profile.getOrAddPaletteIndex(id) < 0) {
                    return;
                }
            }
        }
        for (int i = 0; i < cells.length(); i++) {
            final char character = cells.charAt(i);
            if (character == '-') {
                continue;
            }
            final int index = Character.digit(character, 16);
            if (index < 0 || index >= profile.getPalette().size()) {
                return;
            }
            profile.setCell(i % ShapeProfile.SIZE, i / ShapeProfile.SIZE, (byte) index);
        }

        final CompoundTag tag = itemStack.getOrCreateTag();
        ShapeProfile.removeTag(tag);
        if (!profile.isEmpty()) {
            profile.writeTag(tag);
        }
    }
}