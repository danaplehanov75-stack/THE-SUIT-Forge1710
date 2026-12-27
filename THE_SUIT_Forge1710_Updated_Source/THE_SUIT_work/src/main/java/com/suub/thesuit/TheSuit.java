package com.suub.thesuit;

import com.suub.thesuit.proxy.CommonProxy;
import com.suub.thesuit.entity.EntityTheSuit;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

@Mod(modid = TheSuit.MODID, name = "THE SUIT", version = "1.0.0")
public class TheSuit {
    public static final String MODID = "thesuit";

    @SidedProxy(clientSide = "com.suub.thesuit.proxy.ClientProxy",
                serverSide = "com.suub.thesuit.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        EntityRegistry.registerModEntity(EntityTheSuit.class, "TheSuit", 1, this, 64, 3, true);
        proxy.registerRenderers();
    }
}
