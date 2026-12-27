package top.ringcloud.dialog.integration.kubejs;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.ClassFilter;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import top.ringcloud.dialog.DialogManager;
import top.ringcloud.dialog.network.NetworkHandler;

/**
 * KubeJS plugin entry point. This class is listed in {@code kubejs.plugins.txt} and is only
 * loaded when KubeJS is installed; the rest of RingCloudDialog has no runtime dependency on it.
 */
public final class RingCloudDialogKubeJSPlugin implements KubeJSPlugin {
    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(DialogEvents.GROUP);
    }

    @Override
    public void registerClasses(ClassFilter filter) {
        filter.allow("top.ringcloud.dialog.integration.kubejs");
        filter.allow(DialogEvents.class);
        filter.allow(DialogRegistryKubeEvent.class);
        filter.allow(DialogSequenceBuilder.class);
        filter.allow(DialogEntryBuilder.class);
        filter.allow(DialogOptionBuilder.class);
    }

    @Override
    public void afterScriptsLoaded(ScriptManager manager) {
        if (manager == null || manager.scriptType != ScriptType.SERVER) {
            return;
        }

        DialogRegistryKubeEvent event = new DialogRegistryKubeEvent();
        DialogEvents.REGISTRY.post(ScriptType.SERVER, event);
        DialogManager.getInstance().replaceScriptDialogs(event.buildDialogs());

        // On /reload KubeJS reloads server scripts as well; send the rebuilt dialog table to
        // every online client. During initial startup no player is online yet, and the normal
        // login sync will include these script dialogues.
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            server.execute(() -> NetworkHandler.sendAllDialogsToAllPlayers(
                    DialogManager.getInstance().getAllDialogJsonsForSync()));
        }
    }
}
