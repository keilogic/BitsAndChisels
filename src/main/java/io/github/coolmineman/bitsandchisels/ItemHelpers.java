package io.github.coolmineman.bitsandchisels;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class ItemHelpers {
    private ItemHelpers(){}

    public static ItemStack blockToItem(Block block, BlockEntity entity) {
        return addBlockEntityNbt(new ItemStack(block), entity);
    }

    public static ItemStack addBlockEntityNbt(ItemStack stack, BlockEntity blockEntity) {
        if (blockEntity == null) return stack;
        World world = blockEntity.getWorld();
        if (world == null) return stack;
        NbtCompound compoundTag = blockEntity.createNbt(world.getRegistryManager());
        BlockItem.setBlockEntityData(stack, blockEntity.getType(), compoundTag);
        stack.set(DataComponentTypes.LORE, new LoreComponent(List.of(Text.literal("(+NBT)"))));
        return stack;
    }
}
