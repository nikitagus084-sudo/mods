package com.nightmare.client;

import com.nightmare.NightmareMod;
import com.nightmare.WatcherEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class WatcherRenderer extends MobEntityRenderer<WatcherEntity, BipedEntityModel<WatcherEntity>> {
    private static final Identifier TEX = new Identifier(NightmareMod.ID, "textures/entity/watcher.png");

    public WatcherRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE)), 0.5f);
    }

    @Override public Identifier getTexture(WatcherEntity e) { return TEX; }

    @Override
    protected void scale(WatcherEntity e, MatrixStack m, float tickDelta) {
        m.scale(1.1f, 1.25f, 1.1f);
    }
}
