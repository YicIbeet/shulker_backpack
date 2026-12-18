package org.ibeet.shulkerbackpack.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.IBackpackModel;
import net.p3pp3rf1y.sophisticatedcore.renderdata.RenderInfo;

/**
 * Shared on-back model for the three-layer shulker backpacks.
 *
 * <p>Layer rendering (no_tint, main, accent), the equipped slot and the placement
 * transforms are shared. Subclasses only supply the three texture locations and
 * the cube geometry for each layer. Non-rotated cubes use the shared
 * block-to-entity conversion; rotated elements are separate child parts created
 * by the supplied decorators so their original box UVs and face orientation are
 * preserved.</p>
 */
abstract class ThreeLayerBackpackModel implements IBackpackModel {

    private final ResourceLocation noTintTexture;
    private final ResourceLocation mainTexture;
    private final ResourceLocation accentTexture;
    private final ModelPart noTint;
    private final ModelPart main;
    private final ModelPart accent;

    protected ThreeLayerBackpackModel(ResourceLocation noTintTexture, ResourceLocation mainTexture,
            ResourceLocation accentTexture, CubeListBuilder noTintCubes, CubeListBuilder mainCubes,
            CubeListBuilder accentCubes, Consumer<PartDefinition> mainDecorator,
            Consumer<PartDefinition> accentDecorator) {
        this.noTintTexture = noTintTexture;
        this.mainTexture = mainTexture;
        this.accentTexture = accentTexture;

        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartPose pose = PartPose.offset(0.0F, 24.0F, 0.0F);
        root.addOrReplaceChild("no_tint", noTintCubes, pose);
        PartDefinition mainPart = root.addOrReplaceChild("main", mainCubes, pose);
        mainDecorator.accept(mainPart);
        PartDefinition accentPart = root.addOrReplaceChild("accent", accentCubes, pose);
        accentDecorator.accept(accentPart);
        ModelPart baked = root.bake(64, 64);
        this.noTint = baked.getChild("no_tint");
        this.main = baked.getChild("main");
        this.accent = baked.getChild("accent");
    }

    @Override
    public <L extends LivingEntity, M extends EntityModel<L>> void render(M parentModel, LivingEntity entity,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight, int mainColor, int accentColor,
            Item backpackItem, RenderInfo renderInfo) {
        VertexConsumer noTintConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(this.noTintTexture));
        this.noTint.render(poseStack, noTintConsumer, packedLight, OverlayTexture.NO_OVERLAY);

        float mainRed = ((mainColor >> 16) & 0xFF) / 255.0F;
        float mainGreen = ((mainColor >> 8) & 0xFF) / 255.0F;
        float mainBlue = (mainColor & 0xFF) / 255.0F;
        float accentRed = ((accentColor >> 16) & 0xFF) / 255.0F;
        float accentGreen = ((accentColor >> 8) & 0xFF) / 255.0F;
        float accentBlue = (accentColor & 0xFF) / 255.0F;

        this.main.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(this.mainTexture)),
                packedLight, OverlayTexture.NO_OVERLAY, mainRed, mainGreen, mainBlue, 1.0F);
        this.accent.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(this.accentTexture)),
                packedLight, OverlayTexture.NO_OVERLAY, accentRed, accentGreen, accentBlue, 1.0F);
    }

    @Override
    public void renderBatteryCharge(PoseStack poseStack, MultiBufferSource buffer, int packedLight, float chargeRatio) {
    }

    @Override
    public void renderFluid(PoseStack poseStack, MultiBufferSource buffer, int packedLight, FluidStack fluidStack,
            float fill, boolean left) {
    }

    @Override
    public EquipmentSlot getRenderEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public <L extends LivingEntity, M extends EntityModel<L>> void translateRotateAndScale(M parentModel,
            LivingEntity livingEntity, PoseStack poseStack, boolean wearsArmor) {
        if (livingEntity.isCrouching()) {
            poseStack.translate(0.0, 0.2, 0.0);
            poseStack.mulPose(Vector3f.XP.rotationDegrees(28.647888F));
        }
        poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
        float zOffset = wearsArmor ? -0.35F : -0.3F;
        float yOffset = -0.75F;
        if (livingEntity.isBaby()) {
            zOffset += 0.1F;
            yOffset = 0.3F;
        }
        poseStack.translate(0.0, yOffset, zOffset);
        if (livingEntity instanceof Player) {
            return;
        }
        if (livingEntity.isBaby()) {
            poseStack.scale(0.55F, 0.55F, 0.55F);
        }
        if (livingEntity.getType() == EntityType.ENDERMAN) {
            poseStack.translate(0.0, -0.8, 0.0);
        }
    }
}
