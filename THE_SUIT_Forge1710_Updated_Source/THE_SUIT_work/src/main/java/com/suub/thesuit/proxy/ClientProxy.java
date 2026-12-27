package com.suub.thesuit.proxy;

import com.suub.thesuit.client.RenderTheSuit;
import com.suub.thesuit.entity.EntityTheSuit;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.client.model.ModelBiped;

public class ClientProxy extends CommonProxy {
    @Override
    public void registerRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(EntityTheSuit.class,
                new RenderTheSuit(new ModelBiped(), 0.5F));
    }
}
