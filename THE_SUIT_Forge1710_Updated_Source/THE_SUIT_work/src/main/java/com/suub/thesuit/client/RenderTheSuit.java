package com.suub.thesuit.client;

import com.suub.thesuit.TheSuit;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** Client-side renderer for the blocky THE SUIT character. */
public class RenderTheSuit extends RenderBiped {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(TheSuit.MODID, "textures/entity/the_suit.png");

    public RenderTheSuit(ModelBiped model, float shadowSize) {
        super(model, shadowSize);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
