package io.github.coolmineman.bitsandchisels;

import org.jetbrains.annotations.Nullable;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.render.model.UnbakedModel;
import net.minecraft.util.Identifier;

public class BitsBlockClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ModelLoadingPlugin.register(context -> {
            context.addModels(BitsModelProvider.BITS_BLOCK_MODEL, BitsModelProvider.BITS_BLOCK_ITEM_MODEL, BitsModelProvider.BIT_ITEM_MODEL);
            context.modifyModelOnLoad().register((model, modelContext) -> BitsModelProvider.loadModelResource(modelContext.id(), model));
        });
        BitsAndChisels.DIAMOND_CHISEL.initClient();
        BitsAndChisels.IRON_CHISEL.initClient();
        BitsAndChisels.BIT_ITEM.initClient();
        BitsAndChisels.SMART_CHISEL.initClient();
    }

    public static class BitsModelProvider {
        public static final Identifier BITS_BLOCK_MODEL = BitsAndChisels.id("block/bits_block_model");
        public static final Identifier BITS_BLOCK_ITEM_MODEL = BitsAndChisels.id("item/bits_block");
        public static final Identifier BIT_ITEM_MODEL = BitsAndChisels.id("item/bit_item");

        public static @Nullable UnbakedModel loadModelResource(Identifier resourceId, @Nullable UnbakedModel model) {
            if(resourceId.equals(BITS_BLOCK_MODEL) || resourceId.equals(BITS_BLOCK_ITEM_MODEL)) {
                return new BitsBlockModel.Unbaked();
            } else if (resourceId.equals(BIT_ITEM_MODEL)) {
                return new BitItemModel.Unbaked();
            } else {
                return model;
            }
        }
    }

    
}
