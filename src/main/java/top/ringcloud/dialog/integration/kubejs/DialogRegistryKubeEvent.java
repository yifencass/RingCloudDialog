package top.ringcloud.dialog.integration.kubejs;

import dev.latvian.mods.kubejs.event.KubeEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import top.ringcloud.dialog.Dialog;
import top.ringcloud.dialog.model.DialogSequence;

/**
 * The server-script event object passed to {@code DialogEvents.registry(event => { ... })}.
 * Call {@link #create(String)} once per dialogue ID to obtain a builder.
 */
public final class DialogRegistryKubeEvent implements KubeEvent {
    private final Map<String, DialogSequenceBuilder> builders = new LinkedHashMap<>();

    /**
     * Starts a new dialogue. The ID is the same plain ID used by {@code /dialog show <id>}.
     * Creating the same ID twice during one script reload is rejected.
     */
    public DialogSequenceBuilder create(String id) {
        String checkedId = DialogText.requireNonBlank(id, "Dialog ID");
        if (this.builders.containsKey(checkedId)) {
            throw new IllegalArgumentException("KubeJS dialog '" + checkedId + "' is already registered in this DialogEvents.registry event.");
        }
        DialogSequenceBuilder builder = new DialogSequenceBuilder(checkedId);
        this.builders.put(checkedId, builder);
        return builder;
    }

    /**
     * Builds every registered dialogue. Invalid individual dialogues are logged and skipped so
     * that one script mistake does not discard all valid script dialogues.
     */
    Map<String, DialogSequence> buildDialogs() {
        Map<String, DialogSequence> result = new LinkedHashMap<>();
        for (Map.Entry<String, DialogSequenceBuilder> entry : this.builders.entrySet()) {
            try {
                DialogSequence sequence = entry.getValue().build();
                result.put(sequence.getId(), sequence);
            } catch (RuntimeException exception) {
                Dialog.LOGGER.error("Failed to build KubeJS dialog '{}': {}", entry.getKey(), exception.getMessage(), exception);
            }
        }
        return result;
    }
}
