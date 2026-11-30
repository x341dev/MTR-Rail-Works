package dev.x341.mrw.mod.client;

import dev.x341.mrw.mod.screen.ShapeDesignerScreen;
import org.mtr.mapping.holder.*;

public class ShapeDesignerClientHelper {

    private ShapeDesignerClientHelper() {}

    public static void openScreen(ItemStack stack) {
        MinecraftClient.getInstance().openScreen(new Screen(new ShapeDesignerScreen(stack)));
    }
}
