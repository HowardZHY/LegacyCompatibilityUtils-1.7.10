package space.libs.interfaces;

import net.minecraft.item.ItemStack;

public interface IItemStack {

    default int getItemID() {
        return 0;
    }

    static boolean invalid(ItemStack stack) {
        return stack == null || stack.getItem() == null;
    }
}
