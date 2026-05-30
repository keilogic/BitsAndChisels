package io.github.coolmineman.bitsandchisels;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.fabricmc.fabric.api.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.model.ModelHelper;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.ModelBakeSettings;
import net.minecraft.client.render.model.ModelTextures;
import net.minecraft.client.render.model.UnbakedModel;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

public class BitsBlockModel implements BakedModel, FabricBakedModel {
    public static final SpriteIdentifier SPRITE = new SpriteIdentifier(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE, BitsAndChisels.id("block/null"));
    static boolean frapiwarn = false;

    // *Important Stuff

    private static LRUCache<NbtCompound, Mesh> cache = new LRUCache<>(200); //Should be enough (tm)
    private final Mesh itemMesh;

    public BitsBlockModel() {
        this.itemMesh = null;
    }

    public BitsBlockModel(ItemStack stack) {
        NbtComponent data = stack.get(DataComponentTypes.BLOCK_ENTITY_DATA);
        NbtCompound tag = data == null ? null : data.copyNbt();
        this.itemMesh = tag == null ? null : cache.computeIfAbsent(tag, BitsBlockModel::createItemMesh);
    }

    private static Mesh createItemMesh(NbtCompound tag) {
        BlockState[][][] bits = new BlockState[16][16][16];
        if (BitNbtUtil.read3DBitArray(tag, bits)) {
            return BitMeshes.createMesh(bits, null, null);
        }
        return null;
    }

    @Override
    public void emitBlockQuads(QuadEmitter emitter, BlockRenderView blockView, BlockState state, BlockPos pos, Supplier<Random> randomSupplier, Predicate<Direction> cullTest) {
        BlockEntity blockEntity = blockView.getBlockEntity(pos);
        if (blockEntity instanceof BitsBlockEntity bitsBlockEntity && bitsBlockEntity.mesh != null) {
            bitsBlockEntity.mesh.outputTo(emitter);
        }
    }

    @Override
    public void emitItemQuads(QuadEmitter emitter, Supplier<Random> randomSupplier) {
        if (itemMesh != null) {
            itemMesh.outputTo(emitter);
        }
    }

    //*Stubs

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction face, Random random) {
        if (!frapiwarn) {
            BitsAndChisels.LOGGER.warn("BakedModel.getQuads was just called, this likely means your renderer doesn't support Fabric rendering API. In that case get one that does, I recommend canvas or indigo.");
            frapiwarn = true;
        }
        return Collections.emptyList();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return true;
    }

    @Override
    public boolean hasDepth() {
        return false;
    }

    @Override
    public boolean isSideLit() {
        return true;
    }

    @Override
    public Sprite getParticleSprite() {
        return SPRITE.getSprite();
    }

    @Override
    public ModelTransformation getTransformation() {
        return ModelHelper.MODEL_TRANSFORM_BLOCK;
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    public static class Unbaked implements UnbakedModel {
        @Override
        public void resolve(Resolver resolver) {
        }

        @Override
        public BakedModel bake(ModelTextures textures, Baker baker, ModelBakeSettings settings, boolean ambientOcclusion, boolean isSideLit, ModelTransformation transformation) {
            return new BitsBlockModel();
        }
    }
}
