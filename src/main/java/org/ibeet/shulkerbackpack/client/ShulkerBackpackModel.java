package org.ibeet.shulkerbackpack.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.IBackpackModel;

/**
 * On-back model for the small shulker backpack.
 *
 * <p>Supplies the three-layer geometry (main 12 / accent 6 / no_tint 1) mirrored
 * from the block model, including the 180-degree Blockbench rotations on the
 * rotated panels. Non-rotated cubes use the shared coordinate conversion:
 * {@code x' = 8 - x}, {@code y' = -y}, {@code z' = z - 8.5} under a layer
 * {@code PartPose(0, 24, 0)}. Rotated elements are separate child parts using
 * their pre-rotation box geometry, so their original box UVs and face
 * orientation are preserved after the equivalent entity-space rotation. The
 * shared rendering and placement logic lives in {@link ThreeLayerBackpackModel}.</p>
 */
public final class ShulkerBackpackModel extends ThreeLayerBackpackModel {
    private static final ResourceLocation NO_TINT_TEXTURE = new ResourceLocation(
            "shulker_backpack", "textures/block/shulker_backpack_no_tint.png");
    private static final ResourceLocation MAIN_TEXTURE = new ResourceLocation(
            "shulker_backpack", "textures/block/shulker_backpack_main.png");
    private static final ResourceLocation ACCENT_TEXTURE = new ResourceLocation(
            "shulker_backpack", "textures/block/shulker_backpack_accent.png");

    private static ShulkerBackpackModel instance;

    private ShulkerBackpackModel() {
        super(NO_TINT_TEXTURE, MAIN_TEXTURE, ACCENT_TEXTURE,
                createNoTintCubes(), createMainCubes(), createAccentCubes(),
                ShulkerBackpackModel::addMainRotatedParts,
                ShulkerBackpackModel::addAccentRotatedParts);
    }

    public static IBackpackModel getInstance() {
        if (instance == null) {
            instance = new ShulkerBackpackModel();
        }
        return instance;
    }

    private static CubeListBuilder createNoTintCubes() {
        return CubeListBuilder.create()
                .texOffs(1, 21).addBox(-3.0F, -9.0F, -1.50F, 6.0F, 3.0F, 4.0F)
                ;
    }

    private static CubeListBuilder createMainCubes() {
        return CubeListBuilder.create()
                .texOffs(16, 0).addBox(-4.0F, -7.0F, -2.50F, 0.0F, 7.0F, 6.0F)
                .texOffs(0, 13).addBox(-4.0F, -10.0F, -2.50F, 8.0F, 1.0F, 6.0F)
                .texOffs(22, 20).addBox(-4.0F, -10.0F, -3.50F, 8.0F, 5.0F, 1.0F)
                .texOffs(24, 26).addBox(2.0F, -6.0F, -3.50F, 0.0F, 1.0F, 1.0F)
                .texOffs(10, 0).addBox(-4.0F, -0.0F, -2.50F, 8.0F, 0.0F, 6.0F)
                .texOffs(-6, 0).addBox(-4.0F, -7.0F, -2.50F, 8.0F, 0.0F, 6.0F)
                .texOffs(0, 6).addBox(-4.0F, -7.0F, -2.50F, 8.0F, 7.0F, 0.0F)
                .texOffs(0, 13).addBox(-4.0F, -3.0F, -2.50F, 8.0F, 0.0F, 6.0F)
                ;
    }

    private static CubeListBuilder createAccentCubes() {
        return CubeListBuilder.create()
                .texOffs(16, 0).addBox(-4.0F, -7.0F, -2.50F, 0.0F, 7.0F, 6.0F)
                .texOffs(22, 20).addBox(-4.0F, -10.0F, -3.50F, 8.0F, 5.0F, 1.0F)
                .texOffs(10, 0).addBox(-4.0F, -0.0F, -2.50F, 8.0F, 0.0F, 6.0F)
                .texOffs(0, 6).addBox(-4.0F, -7.0F, -2.50F, 8.0F, 7.0F, 0.0F)
                ;
    }

    private static void addMainRotatedParts(PartDefinition parent) {
        parent.addOrReplaceChild("rotated_6",
                CubeListBuilder.create()
                        .texOffs(22, 26).addBox(2.0F, -1.0F, -1.0F, 0.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -5.0F, -3.50F, 0.0F, -(float) Math.PI, 0.0F));
        parent.addOrReplaceChild("rotated_8",
                CubeListBuilder.create()
                        .texOffs(22, 26).addBox(-4.0F, 1.0F, -1.0F, 4.0F, 0.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, -5.0F, -3.50F, -(float) Math.PI, 0.0F, 0.0F));
        parent.addOrReplaceChild("rotated_14",
                CubeListBuilder.create()
                        .texOffs(0, 6).addBox(-6.0F, -7.0F, 2.0F, 8.0F, 7.0F, 0.0F),
                PartPose.offsetAndRotation(-2.0F, -0.0F, 5.50F, 0.0F, -(float) Math.PI, 0.0F));
        parent.addOrReplaceChild("rotated_16",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(2.0F, -7.0F, -4.0F, 0.0F, 7.0F, 6.0F),
                PartPose.offsetAndRotation(6.0F, -0.0F, -0.50F, 0.0F, -(float) Math.PI, 0.0F));
    }

    private static void addAccentRotatedParts(PartDefinition parent) {
        parent.addOrReplaceChild("rotated_15",
                CubeListBuilder.create()
                        .texOffs(0, 6).addBox(-6.0F, -7.0F, 2.0F, 8.0F, 7.0F, 0.0F),
                PartPose.offsetAndRotation(-2.0F, -0.0F, 5.50F, 0.0F, -(float) Math.PI, 0.0F));
        parent.addOrReplaceChild("rotated_17",
                CubeListBuilder.create()
                        .texOffs(16, 0).addBox(2.0F, -7.0F, -4.0F, 0.0F, 7.0F, 6.0F),
                PartPose.offsetAndRotation(6.0F, -0.0F, -0.50F, 0.0F, -(float) Math.PI, 0.0F));
    }
}
