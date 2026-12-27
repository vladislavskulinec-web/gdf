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
        biped(HunterMod.SHADOW, "shadow", 1.05f, true);
        biped(HunterMod.MASTER, "master", 1f, false);
        biped(HunterMod.TRADER, "trader", 1f, false);
        biped(HunterMod.CLERK, "clerk", 1f, false);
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

    private static <T extends net.minecraft.entity.mob.MobEntity> void biped(
            net.minecraft.entity.EntityType<T> type, String id, float size, boolean horns) {
        EntityModelLayer layer = new EntityModelLayer(new Identifier("hunter", id), "main");
        EntityModelLayerRegistry.registerModelLayer(layer, () -> model(horns));
        Identifier texture = new Identifier("hunter", "textures/entity/" + id + ".png");
        EntityRendererRegistry.register(type, ctx ->
            new BipedEntityRenderer<T, BipedEntityModel<T>>(ctx, new BipedEntityModel<>(ctx.getPart(layer)), 0.5f * size) {
                @Override public Identifier getTexture(T entity) { return texture; }
            });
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
