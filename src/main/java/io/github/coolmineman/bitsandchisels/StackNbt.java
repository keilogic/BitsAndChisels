package io.github.coolmineman.bitsandchisels;

import org.jetbrains.annotations.Nullable;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

public final class StackNbt {
    private StackNbt() {
    }

    public static @Nullable NbtCompound get(ItemStack stack, String key) {
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (component == null || !component.contains(key)) return null;
        NbtElement element = component.copyNbt().get(key);
        return element instanceof NbtCompound ? (NbtCompound) element : null;
    }

    public static void set(ItemStack stack, String key, NbtCompound value) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, root -> root.put(key, value.copy()));
    }

    public static void remove(ItemStack stack, String key) {
        NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (component == null) return;
        NbtCompound root = component.copyNbt();
        root.remove(key);
        if (root.isEmpty()) {
            stack.remove(DataComponentTypes.CUSTOM_DATA);
        } else {
            stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(root));
        }
    }
}
