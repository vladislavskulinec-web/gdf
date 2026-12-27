package hunter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class HunterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        for (HunterMod.Info info : HunterMod.MOBS.values()) {
            EntityModelLayer layer = new EntityModelLayer(new Identifier("hunter", info.id()), "main");
            EntityModelLayerRegistry.registerModelLayer(layer, () -> model(info.horns()));
            Identifier texture = new Identifier("hunter", "textures/entity/" + info.id() + ".png");
            EntityRendererRegistry.register(info.type(), ctx ->
                new BipedEntityRenderer<HunterMob, BipedEntityModel<HunterMob>>(ctx,
                        new BipedEntityModel<>(ctx.getPart(layer)), 0.5f * info.scale()) {
                    @Override public Identifier getTexture(HunterMob entity) { return texture; }
                    @Override protected void scale(HunterMob entity, MatrixStack matrices, float delta) {
                        matrices.scale(info.scale(), info.scale(), info.scale());
                    }
                });
        }
    }

    private static TexturedModelData model(boolean horns) {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0f);
        if (horns) {
            ModelPartData head = data.getRoot().getChild("head");
            head.addChild("horn_left", ModelPartBuilder.create().uv(24, 0).cuboid(-5f, -12f, -1f, 2f, 5f, 2f), ModelTransform.NONE);
            head.addChild("horn_right", ModelPartBuilder.create().uv(24, 0).cuboid(3f, -12f, -1f, 2f, 5f, 2f), ModelTransform.NONE);
        }
        return TexturedModelData.of(data, 64, 64);
    }
}
