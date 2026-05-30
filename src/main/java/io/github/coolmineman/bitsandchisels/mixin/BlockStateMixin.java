package io.github.coolmineman.bitsandchisels.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import io.github.coolmineman.bitsandchisels.duck.CubeRenderStuff;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.LocalRandom;

@Mixin(BlockState.class)
public class BlockStateMixin implements CubeRenderStuff {
    @Unique
    BakedModel oldModel = null;
    @Unique
    BakedQuad[][] quads = null;
    @Unique
    RenderMaterial[][] materials = null;

    @Unique
    private void recomputeIfNeeded() {
        BlockState thiz = (BlockState)(Object)this;
        BlockRenderManager renderman = MinecraftClient.getInstance().getBlockRenderManager();
        BakedModel newModel = renderman.getModel(thiz);
        if (oldModel == null || oldModel != newModel) {
            oldModel = newModel;
            quads = new BakedQuad[7][];
            materials = new RenderMaterial[7][];
            for (Direction d : Direction.values()) {
                BakedModelManager modelman = MinecraftClient.getInstance().getBakedModelManager();
                List<BakedQuad> dQuads = newModel.getQuads(thiz, d, new LocalRandom(0));
                if (dQuads == null || dQuads.isEmpty()) dQuads = modelman.getMissingBlockModel().getQuads(thiz, d, new LocalRandom(0));
                BakedQuad[] localquads = dQuads.toArray(new BakedQuad[0]);
                quads[d.getId()] = localquads;
                materials[d.getId()] = new RenderMaterial[localquads.length];
                for (int i = 0; i < localquads.length; i++) {
                    materials[d.getId()][i] = Renderer.get().materialFinder().blendMode(BlendMode.fromRenderLayer(RenderLayers.getBlockLayer(thiz))).find();
                }
            }
        }
    }

    @Override
    public BakedQuad[] getQuads(int direction) {
        recomputeIfNeeded();
        return quads[direction];
    }

    @Override
    public RenderMaterial[] getMaterials(int direction) {
        recomputeIfNeeded();
        return materials[direction];
    }
    
}
