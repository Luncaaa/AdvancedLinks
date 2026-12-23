package me.lucaaa.advancedlinks.v26_1_3;

import me.lucaaa.advancedlinks.common.AdvancedLinks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

import java.lang.invoke.MethodHandles;

@Mod(value = AdvancedLinks.ID)
public class ForgeAdvancedLinks extends ModAdvancedLinks {
    private final String version;

    public ForgeAdvancedLinks(FMLJavaModLoadingContext context) {
        BusGroup.DEFAULT.register(MethodHandles.lookup(), this);

        this.version = context.getContainer().getModInfo().getVersion().toString();
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        super.onInitialize(event.getServer(), FMLPaths.CONFIGDIR.get(), version);
    }

    @SubscribeEvent
    public void onCommandRegister(RegisterCommandsEvent event) {
        super.registerCommands(event.getDispatcher());
    }

    @SubscribeEvent
    public void onPlayerJoined(PlayerEvent.PlayerLoggedInEvent event) {
        super.onPlayerJoin((ServerPlayer) event.getEntity());
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        super.onStop();
    }

    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean supportsPapi() {
        return false;
    }
}