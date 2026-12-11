package dev.travelboy.firmafins.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

import dev.travelboy.firmafins.FirmaFins;

/**
 * The worn flippers: a humanoid model whose only cubes are on the legs, so it follows the walking and swimming
 * animation of whoever wears it. Per foot: a leather strap round the ankle, a narrow wooden sole under the foot and
 * a wider blade that reaches forward past the toes.
 *
 * <p>Sole and blade sit on a child part ({@code fin}) pivoting at the sole of the foot. Standing, they reach forward like
 * feet; in the swimming pose, toes pointed, they swing in line with the leg and trail behind (see {@link #setSwim}).
 *
 * <p>Texture layout (64 x 32, one per wood in {@code textures/models/armor/}): blade at 0,0 (7 x 1 x 6 cube),
 * sole at 0,8 (5 x 1 x 8 cube), strap at 32,0 (4 x 2 x 4 cube). The left foot mirrors the right.
 */
public class FlipperModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FirmaFins.id("flippers"), "main");

    private final ModelPart rightFin;
    private final ModelPart leftFin;

    public FlipperModel(ModelPart root) {
        super(root);
        this.rightFin = rightLeg.getChild("fin");
        this.leftFin = leftLeg.getChild("fin");
    }

    /**
     * Swings the fins from standing (0, pointing forward) to swimming (1, in line with the leg, trailing behind).
     * Pass the wearer's swim amount ({@code LivingEntity#getSwimAmount}) before rendering.
     */
    public void setSwim(float swimAmount) {
        float angle = swimAmount * (float) (Math.PI / 2);
        rightFin.xRot = angle;
        leftFin.xRot = angle;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeListBuilder none = CubeListBuilder.create();
        root.addOrReplaceChild("head", none, PartPose.ZERO);
        root.addOrReplaceChild("hat", none, PartPose.ZERO);
        root.addOrReplaceChild("body", none, PartPose.ZERO);
        root.addOrReplaceChild("right_arm", none, PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", none, PartPose.offset(5.0F, 2.0F, 0.0F));
        PartDefinition right = root.addOrReplaceChild("right_leg", strap(false), PartPose.offset(-1.9F, 12.0F, 0.0F));
        right.addOrReplaceChild("fin", fin(false), PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition left = root.addOrReplaceChild("left_leg", strap(true), PartPose.offset(1.9F, 12.0F, 0.0F));
        left.addOrReplaceChild("fin", fin(true), PartPose.offset(0.0F, 12.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    /** Leather strap round the ankle, just outside the leg. */
    private static CubeListBuilder strap(boolean mirror) {
        return CubeListBuilder.create().mirror(mirror)
            .texOffs(32, 0).addBox(-2.0F, 9.0F, -2.0F, 4, 2, 4, new CubeDeformation(0.35F));
    }

    /** Sole and blade, relative to the sole of the foot (the fin pivot). */
    private static CubeListBuilder fin(boolean mirror) {
        return CubeListBuilder.create().mirror(mirror)
            // sole under the foot, from the heel to just past the toes
            .texOffs(0, 8).addBox(-2.5F, -0.95F, -6.0F, 5, 1, 8)
            // blade, wider, reaching forward
            .texOffs(0, 0).addBox(-3.5F, -0.95F, -12.0F, 7, 1, 6);
    }
}
