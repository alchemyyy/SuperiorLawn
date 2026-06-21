package none.alchemy.superiorlawn.neoforge;

import none.alchemy.superiorlawn.SuperiorLawn;
import none.alchemy.superiorlawn.gui.SettingsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@Mod(SuperiorLawn.MOD_ID)
public final class SuperiorLawnNeoForge {
    public SuperiorLawnNeoForge(IEventBus modBus, ModContainer container) {
        SuperiorLawn.get().init();
        container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) (modContainer, parent) -> new SettingsScreen(parent));
        modBus.addListener(this::addPackFinders);
    }

    private void addPackFinders(AddPackFindersEvent event) {
        event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath(SuperiorLawn.MOD_ID, "resourcepacks/default"),
                PackType.CLIENT_RESOURCES,
                Component.literal("SuperiorLawn Default"),
                PackSource.BUILT_IN,
                true,
                Pack.Position.TOP
        );
        event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath(SuperiorLawn.MOD_ID, "resourcepacks/32x"),
                PackType.CLIENT_RESOURCES,
                Component.literal("SuperiorLawn 32x"),
                PackSource.BUILT_IN,
                false,
                Pack.Position.TOP
        );
    }
}
