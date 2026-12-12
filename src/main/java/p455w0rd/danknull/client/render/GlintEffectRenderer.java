package p455w0rd.danknull.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

public class GlintEffectRenderer {

    public static void apply(final IBakedModel model, final int damage, final long periodMs) {
        GlStateManager.enableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        GlStateManager.depthFunc(514);
        GlStateManager.disableLighting();
        GlStateManager.blendFunc(SourceFactor.SRC_COLOR, DestFactor.ONE);
        Minecraft.getMinecraft().getTextureManager()
                .bindTexture(new ResourceLocation("minecraft", "textures/misc/enchanted_item_glint.png"));
        GlStateManager.matrixMode(5890);
        GlStateManager.pushMatrix();
        GlStateManager.scale(8.0F, 8.0F, 8.0F);
        final float f = Minecraft.getSystemTime() % periodMs / (float) periodMs / 8.0F;
        GlStateManager.translate(f, 0.0F, 0.0F);
        GlStateManager.rotate(-50.0F, 0.0F, 0.0F, 1.0F);
        switch (damage) {
            case 0:
                RenderModel.render(model, -10092544);
                break;
            case 1:
                RenderModel.render(model, -16777114);
                break;
            case 2:
                RenderModel.render(model, -10066330);
                break;
            case 3:
                RenderModel.render(model, -10066432);
                break;
            case 4:
                RenderModel.render(model, -12097946);
                break;
            case 5:
                RenderModel.render(model, -16751104);
                break;
            case 6:
                RenderModel.render(model, 0xFF8F15D4);
                break;
            case 7:
                RenderModel.render(model, 0xFF0000FF);
                break;
            case -1:
            default:
                RenderModel.render(model, -8372020);
        }
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableLighting();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);
        Minecraft.getMinecraft().getTextureManager().getTexture(TextureMap.LOCATION_BLOCKS_TEXTURE).setBlurMipmap(false,
                true);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
    }

    public static void applySuperShine(final IBakedModel model, final int color, final long periodMs) {
        GlStateManager.enableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        GlStateManager.depthFunc(514);
        GlStateManager.disableLighting();
        GlStateManager.blendFunc(SourceFactor.SRC_COLOR, DestFactor.ONE);
        Minecraft.getMinecraft().getTextureManager()
                .bindTexture(new ResourceLocation("minecraft", "textures/misc/enchanted_item_glint.png"));
        GlStateManager.matrixMode(5890);
        GlStateManager.pushMatrix();
        GlStateManager.scale(8.0F, 8.0F, 8.0F);
        final float f = Minecraft.getSystemTime() % periodMs / (float) periodMs / 8.0F;
        GlStateManager.translate(f, 0.0F, 0.0F);
        GlStateManager.rotate(-50.0F, 0.0F, 0.0F, 1.0F);
        RenderModel.render(model, color);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableLighting();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
    }

}
