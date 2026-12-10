package com.pvz2mod.client.model;

import com.pvz2mod.entity.PlantKind;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PvzPlantModel extends EntityModel<PvzPlantModel.PlantRenderState> {
    public static class PlantRenderState extends LivingEntityRenderState {
        public PlantKind kind = PlantKind.PEASHOOTER;
    }

    private final ModelPart leaves;
    private final ModelPart stem;
    private final ModelPart shooterHead;
    private final ModelPart sunflowerHead;
    private final ModelPart wallnutBody;
    private final ModelPart mushroomBody;
    private final ModelPart cherryPair;

    public PvzPlantModel(ModelPart root) {
        super(root);
        this.leaves = root.getChild("leaves");
        this.stem = root.getChild("stem");
        this.shooterHead = root.getChild("shooter_head");
        this.sunflowerHead = root.getChild("sunflower_head");
        this.wallnutBody = root.getChild("wallnut_body");
        this.mushroomBody = root.getChild("mushroom_body");
        this.cherryPair = root.getChild("cherry_pair");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 1. Base de 4 hojas (para plantas con tallo)
        PartDefinition leaves = root.addOrReplaceChild("leaves", CubeListBuilder.create(), PartPose.ZERO);
        leaves.addOrReplaceChild("leaf_n", CubeListBuilder.create().texOffs(0, 24).addBox(-3.0F, 22.0F, -8.5F, 6.0F, 1.5F, 6.0F), PartPose.rotation(0.18F, 0.0F, 0.0F));
        leaves.addOrReplaceChild("leaf_s", CubeListBuilder.create().texOffs(0, 24).addBox(-3.0F, 22.0F, 2.5F, 6.0F, 1.5F, 6.0F), PartPose.rotation(-0.18F, 0.0F, 0.0F));
        leaves.addOrReplaceChild("leaf_e", CubeListBuilder.create().texOffs(0, 24).addBox(2.5F, 22.0F, -3.0F, 6.0F, 1.5F, 6.0F), PartPose.rotation(0.0F, 0.0F, 0.18F));
        leaves.addOrReplaceChild("leaf_w", CubeListBuilder.create().texOffs(0, 24).addBox(-8.5F, 22.0F, -3.0F, 6.0F, 1.5F, 6.0F), PartPose.rotation(0.0F, 0.0F, -0.18F));

        // 2. Tallo
        root.addOrReplaceChild("stem", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, 12.0F, -1.5F, 3.0F, 10.5F, 3.0F)
                        .texOffs(0, 14).addBox(-2.5F, 11.0F, -2.5F, 5.0F, 2.0F, 5.0F),
                PartPose.ZERO);

        // 3. Cabeza de Lanzaguisantes / Hielaguisantes / Repetidora / Lanzamaíz / Boomerang / Bocadragón
        PartDefinition shooter = root.addOrReplaceChild("shooter_head", CubeListBuilder.create()
                        .texOffs(12, 0).addBox(-5.0F, -9.5F, -5.0F, 10.0F, 9.5F, 10.0F),
                PartPose.offset(0.0F, 11.5F, 0.0F));
        shooter.addOrReplaceChild("back_leaf", CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-2.0F, -8.5F, 5.0F, 4.0F, 3.0F, 3.5F),
                PartPose.rotation(-0.35F, 0.0F, 0.0F));
        shooter.addOrReplaceChild("snout_base", CubeListBuilder.create()
                        .texOffs(12, 19).addBox(-2.5F, -6.5F, -9.0F, 5.0F, 5.0F, 4.0F),
                PartPose.ZERO);
        shooter.addOrReplaceChild("snout_rim", CubeListBuilder.create()
                        .texOffs(12, 19).addBox(-3.5F, -7.5F, -11.5F, 7.0F, 7.0F, 2.5F),
                PartPose.ZERO);

        // 4. Cabeza de Girasol (corona ancha de pétalos + cara plana, sin trompeta)
        PartDefinition sunflower = root.addOrReplaceChild("sunflower_head", CubeListBuilder.create()
                        .texOffs(12, 0).addBox(-7.0F, -12.0F, -2.0F, 14.0F, 14.0F, 3.0F)
                        .texOffs(12, 19).addBox(-4.5F, -9.5F, -3.5F, 9.0F, 9.0F, 3.0F),
                PartPose.offset(0.0F, 11.5F, 0.0F));
        sunflower.addOrReplaceChild("sun_back", CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-4.0F, -9.0F, 1.0F, 8.0F, 8.0F, 1.5F),
                PartPose.ZERO);

        // 5. Nuez (Wall-nut): cuerpo grande ovalado directo en el suelo
        root.addOrReplaceChild("wallnut_body", CubeListBuilder.create()
                        .texOffs(12, 0).addBox(-6.5F, 6.0F, -5.5F, 13.0F, 16.0F, 11.0F)
                        .texOffs(12, 19).addBox(-5.0F, 4.0F, -4.5F, 10.0F, 2.0F, 9.0F)
                        .texOffs(0, 24).addBox(-5.5F, 22.0F, -5.0F, 11.0F, 2.0F, 10.0F),
                PartPose.ZERO);

        // 6. Seta Desesporada (Puff-shroom): sombrero ancho de hongo + tallo corto
        PartDefinition mush = root.addOrReplaceChild("mushroom_body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, 16.0F, -3.5F, 7.0F, 8.0F, 7.0F)
                        .texOffs(12, 0).addBox(-6.5F, 9.5F, -6.5F, 13.0F, 7.0F, 13.0F)
                        .texOffs(12, 19).addBox(-2.0F, 18.0F, -5.5F, 4.0F, 3.5F, 2.5F),
                PartPose.ZERO);
        mush.addOrReplaceChild("mush_top", CubeListBuilder.create()
                        .texOffs(12, 0).addBox(-4.5F, 7.5F, -4.5F, 9.0F, 2.0F, 9.0F),
                PartPose.ZERO);

        // 7. Petacereza (Cherry Bomb): dos cerezas unidas con tallos
        root.addOrReplaceChild("cherry_pair", CubeListBuilder.create()
                        .texOffs(12, 0).addBox(-8.0F, 12.0F, -4.0F, 7.5F, 7.5F, 7.5F)
                        .texOffs(12, 0).addBox(0.5F, 12.0F, -4.0F, 7.5F, 7.5F, 7.5F)
                        .texOffs(0, 24).addBox(-4.5F, 6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                        .texOffs(0, 24).addBox(2.5F, 6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                        .texOffs(0, 24).addBox(-3.5F, 4.5F, -1.5F, 7.0F, 2.0F, 3.0F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(PlantRenderState state) {
        super.setupAnim(state);

        // Ocultar todo por defecto y activar según el tipo de planta
        this.leaves.visible = false;
        this.stem.visible = false;
        this.shooterHead.visible = false;
        this.sunflowerHead.visible = false;
        this.wallnutBody.visible = false;
        this.mushroomBody.visible = false;
        this.cherryPair.visible = false;

        float t = state.ageInTicks;
        float sway = (float) Math.sin(t * 0.12F) * 0.08F;
        float bob = (float) Math.sin(t * 0.16F) * 0.5F;
        float yaw = state.yRot * ((float) Math.PI / 180F);

        switch (state.kind) {
            case SUNFLOWER -> {
                this.leaves.visible = true;
                this.stem.visible = true;
                this.sunflowerHead.visible = true;
                this.sunflowerHead.yRot = yaw + sway * 1.4F;
                this.sunflowerHead.zRot = sway * 1.2F;
                this.sunflowerHead.y = 11.5F + bob * 0.5F;
            }
            case WALLNUT -> {
                this.wallnutBody.visible = true;
                this.wallnutBody.zRot = sway * 0.55F;
                this.wallnutBody.yRot = yaw;
            }
            case PUFF_SHROOM -> {
                this.mushroomBody.visible = true;
                this.mushroomBody.y = bob * 0.8F;
                this.mushroomBody.yRot = yaw;
                this.mushroomBody.xRot = sway * 0.45F;
            }
            case CHERRY_BOMB -> {
                this.cherryPair.visible = true;
                this.cherryPair.y = (float) Math.abs(Math.sin(t * 0.25F)) * -2.0F;
                this.cherryPair.zRot = sway * 1.5F;
            }
            default -> {
                this.leaves.visible = true;
                this.stem.visible = true;
                this.shooterHead.visible = true;
                this.shooterHead.yRot = yaw;
                this.shooterHead.xRot = (float) Math.sin(t * 0.15F) * 0.06F;
                this.shooterHead.y = 11.5F + bob * 0.5F;
            }
        }
    }
}
