package com.mahghuuuls.justananvil.client;

import com.mahghuuuls.justananvil.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
public final class RepairIcons {
    private static final ResourceLocation GOLD = new ResourceLocation(Tags.MOD_ID,"item/gold");
    private static final ResourceLocation GRAY = new ResourceLocation(Tags.MOD_ID,"item/gray");
    private static IBakedModel gold, gray;

    @SubscribeEvent public static void textures(TextureStitchEvent.Pre event) {
        for (ResourceLocation model : new ResourceLocation[]{GOLD, GRAY}) {
            for (ResourceLocation texture : ModelLoaderRegistry.getModelOrMissing(model).getTextures()) {
                event.getMap().registerSprite(texture);
            }
        }
    }

    private static IBakedModel bake(ResourceLocation key) {
        IModel model = ModelLoaderRegistry.getModelOrMissing(key);
        return model.bake(model.getDefaultState(), DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
    }

    @SubscribeEvent public static void models(ModelBakeEvent event) {
        gold = bake(GOLD);
        gray = bake(GRAY);
    }

    static void draw(int x, int y, boolean all, boolean enabled) {
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack anvil = new ItemStack(Blocks.ANVIL);
        RenderHelper.enableGUIStandardItemLighting();
        if (!all && enabled) {
            mc.getRenderItem().renderItemIntoGUI(anvil,x,y);
        } else {
            mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            GlStateManager.pushMatrix();
            GlStateManager.translate(x+8,y+8,100);
            GlStateManager.scale(16,-16,16);
            GlStateManager.enableRescaleNormal();
            GlStateManager.color(1,1,1,1);
            IBakedModel model = ForgeHooksClient.handleCameraTransforms(enabled ? gold : gray,
                    ItemCameraTransforms.TransformType.GUI,false);
            mc.getRenderItem().renderItem(anvil,model);
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
        }
        RenderHelper.disableStandardItemLighting();
    }
}
