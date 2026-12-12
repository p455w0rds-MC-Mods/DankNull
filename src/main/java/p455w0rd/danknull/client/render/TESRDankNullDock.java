package p455w0rd.danknull.client.render;

import java.util.Collections;
import java.util.List;

import javax.vecmath.Matrix4f;

import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.opengl.GL11;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.common.util.Constants;
import p455w0rd.danknull.DankNull;
import p455w0rd.danknull.blocks.BlockDankNullDock;
import p455w0rd.danknull.blocks.tiles.TileDankNullDock;
import p455w0rd.danknull.items.DankItems;
import p455w0rd.danknull.util.Tags;

@Mod.EventBusSubscriber(modid = DankNull.MOD_ID, value = Side.CLIENT)
public class TESRDankNullDock extends TileEntitySpecialRenderer<TileDankNullDock> {
    private static final ModelResourceLocation ITEM_MODEL = new ModelResourceLocation(
            BlockDankNullDock.REGISTRY_NAME, "inventory");

    @SubscribeEvent
    public static void registerModel(final ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(DankItems.DANKNULL_DOCK_ITEM, 0, ITEM_MODEL);
        ClientRegistry.bindTileEntitySpecialRenderer(TileDankNullDock.class, new TESRDankNullDock());
    }

    @SubscribeEvent
    public static void onModelBake(final ModelBakeEvent event) {
        final IBakedModel model = event.getModelRegistry().getObject(ITEM_MODEL);
        if (model == null) {
            return;
        }
        final DockItemRenderer renderer = new DockItemRenderer(model);
        DankItems.DANKNULL_DOCK_ITEM.setTileEntityItemStackRenderer(renderer);
        final IBakedModel loaded = new BakedModelWrapper<IBakedModel>(model) {
            @Override
            public boolean isBuiltInRenderer() {
                return true;
            }

            @Override
            public Pair<? extends IBakedModel, Matrix4f> handlePerspective(final TransformType transform) {
                renderer.transform = transform;
                return Pair.of(this, model.handlePerspective(transform).getRight());
            }
        };
        event.getModelRegistry().putObject(ITEM_MODEL, new BakedModelWrapper<IBakedModel>(model) {
            private final ItemOverrideList overrides = new ItemOverrideList(Collections.emptyList()) {
                @Override
                public IBakedModel handleItemState(final IBakedModel original, final ItemStack stack,
                        final World world, final EntityLivingBase entity) {
                    final NBTTagCompound data = stack.getSubCompound(Tags.BLOCK_ENTITY_TAG);
                    return data != null && data.hasKey(Tags.DOCKED_STACK, Constants.NBT.TAG_COMPOUND)
                            ? loaded : model.getOverrides().handleItemState(model, stack, world, entity);
                }
            };

            @Override
            public ItemOverrideList getOverrides() {
                return this.overrides;
            }
        });
    }

    private static final class DockItemRenderer extends TileEntityItemStackRenderer {
        private final IBakedModel model;
        private TransformType transform = TransformType.NONE;

        private DockItemRenderer(final IBakedModel model) {
            this.model = model;
        }

        @Override
        public void renderByItem(final ItemStack stack, final float partialTicks) {
            final TransformType perspective = this.transform;
            this.transform = TransformType.NONE;
            RenderModel.render(this.model, stack);
            final NBTTagCompound data = stack.getSubCompound(Tags.BLOCK_ENTITY_TAG);
            final ItemStack dank = data == null ? ItemStack.EMPTY : new ItemStack(data.getCompoundTag(Tags.DOCKED_STACK));
            if (dank.isEmpty()) {
                return;
            }
            final TileEntityItemStackRenderer renderer = dank.getItem().getTileEntityItemStackRenderer();
            final double scale = BlockDankNullDock.DANK_SCALE;
            final boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
            GlStateManager.pushMatrix();
            try {
                GlStateManager.translate(0.5D, BlockDankNullDock.DANK_CENTER_Y, 0.5D);
                GlStateManager.scale(scale, scale, scale);
                GlStateManager.enableBlend();
                if (renderer instanceof DankNullRenderer) {
                    GlStateManager.translate(-0.5D, -0.5D, -0.5D);
                    ((DankNullRenderer) renderer).renderDockItemContents(dank, perspective);
                } else {
                    Minecraft.getMinecraft().getRenderItem().renderItem(dank, TransformType.NONE);
                }
            } finally {
                GlStateManager.popMatrix();
                if (!blend) {
                    GlStateManager.disableBlend();
                }
            }
        }
    }

    @Override
    public void render(final TileDankNullDock dock, final double x, final double y, final double z,
            final float partialTicks, final int destroyStage, final float alpha) {
        final ItemStack dank = dock.getDank();
        if (!dank.isEmpty()) {
            GlStateManager.pushMatrix();
            try {
                GlStateManager.translate(x + 0.5D, y + BlockDankNullDock.DANK_CENTER_Y, z + 0.5D);
                final double scale = BlockDankNullDock.DANK_SCALE;
                GlStateManager.scale(scale, scale, scale);
                final TileEntityItemStackRenderer renderer = dank.getItem().getTileEntityItemStackRenderer();
                if (renderer instanceof DankNullRenderer) {
                    ((DankNullRenderer) renderer).renderDocked(dank, dock.getDisplayItem(), dock.isDisplayGhost());
                } else if (MinecraftForgeClient.getRenderPass() == 0) {
                    Minecraft.getMinecraft().getRenderItem().renderItem(dank, TransformType.NONE);
                }
            } finally {
                GlStateManager.popMatrix();
            }
        }
    }

    @SubscribeEvent
    public static void drawOutline(final DrawBlockHighlightEvent event) {
        final RayTraceResult target = event.getTarget();
        if (target == null || target.typeOfHit != RayTraceResult.Type.BLOCK) {
            return;
        }
        final EntityPlayer player = event.getPlayer();
        final BlockPos pos = target.getBlockPos();
        final Block block = player.world.getBlockState(pos).getBlock();
        if (!(block instanceof BlockDankNullDock) || !player.world.getWorldBorder().contains(pos)) {
            return;
        }

        final float partialTicks = event.getPartialTicks();
        final double x = player.lastTickPosX + (player.posX - player.lastTickPosX) * partialTicks;
        final double y = player.lastTickPosY + (player.posY - player.lastTickPosY) * partialTicks;
        final double z = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partialTicks;
        final List<AxisAlignedBB> shape = ((BlockDankNullDock) block).getShape(player.world, pos);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        GlStateManager.glLineWidth(2F);
        GlStateManager.disableTexture2D();
        GlStateManager.depthMask(false);
        try {
            for (final AxisAlignedBB box : shape) {
                RenderGlobal.drawSelectionBoundingBox(box.grow(0.002D).offset(pos).offset(-x, -y, -z),
                        0F, 0F, 0F, 0.4F);
            }
        } finally {
            GlStateManager.depthMask(true);
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
        }
        event.setCanceled(true);
    }
}
