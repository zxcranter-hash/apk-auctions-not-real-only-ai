package com.teamvisuals.visuals;

import com.google.common.collect.ImmutableList;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ItemLayerModel;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.commons.lang3.tuple.Pair;

import javax.vecmath.Matrix4f;
import java.util.List;

/** Катана в руке вместо всех мечей. Только внешний вид: значок в инвентаре и урон не меняются. */
public class Katana {

    public static final String[] STYLES = {"Red", "Blue", "Sakura", "Void", "Gold"};
    private static final String[] SWORDS = {"wooden_sword", "stone_sword", "iron_sword", "golden_sword", "diamond_sword"};
    private static final IBakedModel[] KATANAS = new IBakedModel[STYLES.length];

    private static ResourceLocation texture(int style) {
        return new ResourceLocation("visuals", "items/katana_" + style);
    }

    @SubscribeEvent
    public void onStitch(TextureStitchEvent.Pre event) {
        for (int i = 0; i < STYLES.length; i++) event.getMap().registerSprite(texture(i));
    }

    @SubscribeEvent
    public void onBake(ModelBakeEvent event) {
        for (int i = 0; i < STYLES.length; i++) {
            KATANAS[i] = new ItemLayerModel(ImmutableList.of(texture(i))).bake(TRSRTransformation.identity(),
                    DefaultVertexFormats.ITEM,
                    location -> Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(location.toString()));
        }
        for (String sword : SWORDS) {
            ModelResourceLocation name = new ModelResourceLocation("minecraft:" + sword, "inventory");
            IBakedModel original = event.getModelRegistry().getObject(name);
            if (original != null) event.getModelRegistry().putObject(name, new Swap(original));
        }
    }

    /** Обычный меч, но в руке (от первого и третьего лица) показывается катана. */
    private static class Swap implements IBakedModel {
        private final IBakedModel original;

        Swap(IBakedModel original) { this.original = original; }

        @Override
        public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
            Pair<? extends IBakedModel, Matrix4f> pair = original.handlePerspective(type);
            boolean inHand = type == ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND
                    || type == ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND
                    || type == ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND
                    || type == ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND;
            if (!inHand || !Settings.on("katana")) return pair;
            // положение берём от меча, а форму - от катаны
            return Pair.of(KATANAS[Math.floorMod(Settings.get("katanaStyle"), STYLES.length)], pair.getRight());
        }

        @Override
        public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) { return original.getQuads(state, side, rand); }

        @Override
        public boolean isAmbientOcclusion() { return original.isAmbientOcclusion(); }

        @Override
        public boolean isGui3d() { return original.isGui3d(); }

        @Override
        public boolean isBuiltInRenderer() { return original.isBuiltInRenderer(); }

        @Override
        public TextureAtlasSprite getParticleTexture() { return original.getParticleTexture(); }

        @Override
        public ItemCameraTransforms getItemCameraTransforms() { return original.getItemCameraTransforms(); }

        @Override
        public ItemOverrideList getOverrides() { return original.getOverrides(); }
    }
}
