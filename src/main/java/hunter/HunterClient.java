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
        biped(HunterMod.SHADOW, "shadow", 1.05f, 2);
        biped(HunterMod.MASTER, "master", 1f, 0);
        biped(HunterMod.TRADER, "trader", 1f, 0);
        biped(HunterMod.CLERK, "clerk", 1f, 0);
        for (HunterMod.Info info : HunterMod.MOBS.values()) {
            EntityModelLayer layer = new EntityModelLayer(new Identifier("hunter", info.id()), "main");
            EntityModelLayerRegistry.registerModelLayer(layer, () -> model(info.id().equals("jade_warden") ? 3 : info.horns() ? 1 : 0));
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
            net.minecraft.entity.EntityType<T> type, String id, float size, int style) {
        EntityModelLayer layer = new EntityModelLayer(new Identifier("hunter", id), "main");
        EntityModelLayerRegistry.registerModelLayer(layer, () -> model(style));
        Identifier texture = new Identifier("hunter", "textures/entity/" + id + ".png");
        EntityRendererRegistry.register(type, ctx ->
            new BipedEntityRenderer<T, BipedEntityModel<T>>(ctx, new BipedEntityModel<>(ctx.getPart(layer)), 0.5f * size) {
                @Override public Identifier getTexture(T entity) { return texture; }
            });
    }

    // 1 роги, 2 тіньовий воїн, 3 нефритовий страж
    private static TexturedModelData model(int style) {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0f);
        ModelPartData root = data.getRoot();
        if (style == 1 || style == 3) {
            float height = style == 3 ? 9f : 5f;
            ModelPartData head = root.getChild("head");
            head.addChild("horn_left", ModelPartBuilder.create().uv(24, 0).cuboid(-5f, -7f - height, -1f, 2f, height, 2f), ModelTransform.NONE);
            head.addChild("horn_right", ModelPartBuilder.create().uv(24, 0).cuboid(3f, -7f - height, -1f, 2f, height, 2f), ModelTransform.NONE);
        }
        if (style >= 2) {
            root.getChild("right_arm").addChild("pad", ModelPartBuilder.create().uv(0, 32).cuboid(-4f, -4f, -3f, 6f, 4f, 6f), ModelTransform.NONE);
            root.getChild("left_arm").addChild("pad", ModelPartBuilder.create().uv(0, 32).cuboid(-2f, -4f, -3f, 6f, 4f, 6f), ModelTransform.NONE);
            root.getChild("body").addChild("cape", ModelPartBuilder.create().uv(0, 44).cuboid(-5f, 0f, 2.5f, 10f, 18f, 1f), ModelTransform.NONE);
        }
        return TexturedModelData.of(data, 64, 64);
    }
}
