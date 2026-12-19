package com.teamvisuals.visuals;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = "visuals", name = "Team Visuals", version = "5.0", acceptedMinecraftVersions = "[1.12.2]", clientSideOnly = true)
public class VisualsMod {

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Settings.load(event.getSuggestedConfigurationFile());
        // модели загружаются раньше init, поэтому катану регистрируем здесь
        MinecraftForge.EVENT_BUS.register(new Katana());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new RenderEvents());
        MinecraftForge.EVENT_BUS.register(new KeybindEvents());
        MinecraftForge.EVENT_BUS.register(new ExtraRenderFeatures());
        MinecraftForge.EVENT_BUS.register(new BlockOutline());
        MinecraftForge.EVENT_BUS.register(new Crosshair());
        MinecraftForge.EVENT_BUS.register(new SkyColor());
        MinecraftForge.EVENT_BUS.register(new ClientPanel());
        MinecraftForge.EVENT_BUS.register(new HandView());
        MinecraftForge.EVENT_BUS.register(new ChatEditor());
        MinecraftForge.EVENT_BUS.register(new MenuReplacer());
        MinecraftForge.EVENT_BUS.register(new ConeHat());
        MinecraftForge.EVENT_BUS.register(new HitParticles());
        MinecraftForge.EVENT_BUS.register(new Hud());
        MinecraftForge.EVENT_BUS.register(new Friends());
        MinecraftForge.EVENT_BUS.register(new EnchantColor());
        MinecraftForge.EVENT_BUS.register(new WorldFx());
        MinecraftForge.EVENT_BUS.register(new Wings());
        MinecraftForge.EVENT_BUS.register(new Extras());
        MinecraftForge.EVENT_BUS.register(new GlassScreens());
        MinecraftForge.EVENT_BUS.register(new Cosmetics());
        MinecraftForge.EVENT_BUS.register(new HandsBoth());
        MinecraftForge.EVENT_BUS.register(new Pets());
        MinecraftForge.EVENT_BUS.register(new SkyParticles());
        MinecraftForge.EVENT_BUS.register(new Configs());
        MinecraftForge.EVENT_BUS.register(new Optimization());
        MinecraftForge.EVENT_BUS.register(new Crystals());
        MinecraftForge.EVENT_BUS.register(new Lyrics());
        MinecraftForge.EVENT_BUS.register(new Music());
        Music.folder(); // создаём папку для своих песен
    }
}
