package org.ibeet.shulkerbackpack.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.IBackpackModel;

/**
 * On-back model for the large shulker backpack.
 *
 * <p>Supplies the large three-layer geometry (main 7 / accent 2 / no_tint 3),
 * with two 180-degree Blockbench plates in the main layer. Non-rotated cubes use
 * the shared block-to-entity conversion (x' = 8 - x, y' = -y, z' = z - 8.5)
 * under a layer PartPose(0, 24, 0). Rotated plates are child parts using their
 * pre-rotation box geometry and PartPose rotation so the original box UVs are
 * preserved. {@code box_main}/{@code box_accent} use the inferred Box UV origin
 * (0, 0); the source bbmodel has no explicit uv_offset for them. The shared
 * rendering and placement logic lives in {@link ThreeLayerBackpackModel}.</p>
 */
public final class LargeShulkerBackpackModel extends ThreeLayerBackpackModel {
    private static final ResourceLocation NO_TINT_TEXTURE = new ResourceLocation(
            "shulker_backpack", "textures/block/large_shulker_backpack_no_tint.png");
    private static final ResourceLocation MAIN_TEXTURE = new ResourceLocation(
            "shulker_backpack", "textures/block/large_shulker_backpack_main.png");
    private static final ResourceLocation ACCENT_TEXTURE = new ResourceLocation(
            "shulker_backpack", "textures/block/large_shulker_backpack_accent.png");

    private static LargeShulkerBackpackModel instance;

    private LargeShulkerBackpackModel() {
        super(NO_TINT_TEXTURE, MAIN_TEXTURE, ACCENT_TEXTURE,
                createNoTintCubes(), createMainCubes(), createAccentCubes(),
                LargeShulkerBackpackModel::addMainRotatedParts,
                ignored -> {
                });
    }

    public static IBackpackModel getInstance() {
        if (instance == null) {
            instance = new LargeShulkerBackpackModel();
        }
        return instance;
    }

    private static CubeListBuilder createNoTintCubes() {
        return CubeListBuilder.create()
                .texOffs(0, 21).addBox(-3.0F, -12.0F, -2.50F, 6.0F, 5.0F, 6.0F)
                .texOffs(34, 6).addBox(-4.0F, -11.0F, -1.50F, 1.0F, 4.0F, 4.0F)
                .texOffs(34, 6).addBox(3.0F, -11.0F, -1.50F, 1.0F, 4.0F, 4.0F)
                ;
    }

    private static CubeListBuilder createMainCubes() {
        return CubeListBuilder.create()
                .texOffs(0, 14).addBox(-5.0F, -13.0F, -2.50F, 10.0F, 1.0F, 6.0F)
                .texOffs(24, 21).addBox(-5.0F, -13.0F, -3.50F, 10.0F, 5.0F, 1.0F)
                .texOffs(32, 17).addBox(2.0F, -9.0F, -3.50F, 0.0F, 1.0F, 1.0F)
                .texOffs(0, 0).addBox(-5.0F, -7.0F, -3.50F, 10.0F, 7.0F, 7.0F)
                .texOffs(24, 27).addBox(-3.0F, -4.0F, -4.50F, 6.0F, 4.0F, 1.0F)
                ;
    }

    private static CubeListBuilder createAccentCubes() {
        return CubeListBuilder.create()
                .texOffs(24, 21).addBox(-5.0F, -13.0F, -3.50F, 10.0F, 5.0F, 1.0F)
                .texOffs(0, 0).addBox(-5.0F, -7.0F, -3.50F, 10.0F, 7.0F, 7.0F)
                ;
    }

    private static void addMainRotatedParts(PartDefinition parent) {
        parent.addOrReplaceChild("rotated_3",
                CubeListBuilder.create()
                        .texOffs(32, 15).addBox(2.0F, -1.0F, -1.0F, 0.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, -3.50F, 0.0F, -(float) Math.PI, 0.0F));
        parent.addOrReplaceChild("rotated_5",
                CubeListBuilder.create()
                        .texOffs(32, 14).addBox(-4.0F, 1.0F, -1.0F, 4.0F, 0.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, -8.0F, -3.50F, -(float) Math.PI, 0.0F, 0.0F));
    }
}
