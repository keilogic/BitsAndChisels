package io.github.coolmineman.bitsandchisels;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.coolmineman.bitsandchisels.blueprints.Blueprint;
import io.github.coolmineman.bitsandchisels.chisel.DiamondChisel;
import io.github.coolmineman.bitsandchisels.chisel.IronChisel;
import io.github.coolmineman.bitsandchisels.chisel.SmartChisel;
import io.github.coolmineman.bitsandchisels.wrench.WrenchItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class BitsAndChisels implements ModInitializer {

	public static final String MODID = "bitsandchisels";

	public static final Logger LOGGER = LoggerFactory.getLogger("BitsAndChisels");

	public static final BitsBlock BITS_BLOCK = new BitsBlock(AbstractBlock.Settings.create().registryKey(blockKey("bits_block")).nonOpaque().dynamicBounds().strength(4.0f).luminance(s -> s.get(BitsBlock.LIGHT_LEVEL)));
	public static final BlockItem BITS_BLOCK_ITEM = new BlockItem(BITS_BLOCK, itemSettings("bits_block").useBlockPrefixedTranslationKey());
	public static final DiamondChisel DIAMOND_CHISEL = new DiamondChisel(itemSettings("diamond_chisel"));
	public static final IronChisel IRON_CHISEL = new IronChisel(itemSettings("iron_chisel"));
	public static final SmartChisel SMART_CHISEL = new SmartChisel(itemSettings("smart_chisel"));
	public static final WrenchItem WRENCH_ITEM = new WrenchItem(itemSettings("wrench"));
	public static final Blueprint BLUEPRINT = new Blueprint(itemSettings("blueprint").maxCount(1));
	public static BlockEntityType<BitsBlockEntity> BITS_BLOCK_ENTITY;

	public static final ItemGroup ITEM_GROUP = FabricItemGroup.builder().icon(BitsAndChisels::getDiamondChiselStack).displayName(Text.translatable("itemGroup.bitsandchisels.bitsandchisels")).entries((context, entries) -> {
		entries.add(DIAMOND_CHISEL);
		entries.add(IRON_CHISEL);
		entries.add(SMART_CHISEL);
		entries.add(WRENCH_ITEM);
		entries.add(BLUEPRINT);
	}).build();

	public static final BitItem BIT_ITEM = new BitItem(itemSettings("bit_item").maxCount(1_000_000_000));

	//Hack around "Cannot reference a field before it is defined"
	private static ItemStack getDiamondChiselStack() {
		return new ItemStack(DIAMOND_CHISEL);
	}

	public static Identifier id(String path) {
		return Identifier.of(MODID, path);
	}

	private static RegistryKey<Block> blockKey(String path) {
		return RegistryKey.of(RegistryKeys.BLOCK, id(path));
	}

	private static RegistryKey<Item> itemKey(String path) {
		return RegistryKey.of(RegistryKeys.ITEM, id(path));
	}

	private static Item.Settings itemSettings(String path) {
		return new Item.Settings().registryKey(itemKey(path));
	}

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
		Registry.register(Registries.BLOCK, id("bits_block"), BITS_BLOCK);
		BITS_BLOCK_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("bits_block_entity"), FabricBlockEntityTypeBuilder.create(BitsBlockEntity::new, BITS_BLOCK).build());
		Registry.register(Registries.ITEM, id("bits_block"), BITS_BLOCK_ITEM);
		Registry.register(Registries.ITEM, id("diamond_chisel"), DIAMOND_CHISEL);
		Registry.register(Registries.ITEM, id("iron_chisel"), IRON_CHISEL);
		Registry.register(Registries.ITEM, id("smart_chisel"), SMART_CHISEL);
		Registry.register(Registries.ITEM, id("bit_item"), BIT_ITEM);
		Registry.register(Registries.ITEM, id("wrench"), WRENCH_ITEM);
		Registry.register(Registries.ITEM, id("blueprint"), BLUEPRINT);

		Registry.register(Registries.ITEM_GROUP, id(MODID), ITEM_GROUP);

		PayloadTypeRegistry.playC2S().register(BitsActionPayload.ID, BitsActionPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(BitsActionPayload.ID, BitsActionPayload::receive);
	}
	
}
