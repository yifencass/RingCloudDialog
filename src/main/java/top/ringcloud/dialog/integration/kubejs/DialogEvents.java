package top.ringcloud.dialog.integration.kubejs;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

/**
 * KubeJS event group exposed to server scripts as {@code DialogEvents}.
 */
public final class DialogEvents {
    public static final EventGroup GROUP = EventGroup.of("DialogEvents");
    public static final EventHandler REGISTRY = GROUP.server("registry", () -> DialogRegistryKubeEvent.class);

    private DialogEvents() {
    }
}
