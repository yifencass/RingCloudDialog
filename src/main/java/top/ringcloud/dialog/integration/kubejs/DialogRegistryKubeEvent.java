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
     * Declarative RingCloudDialog 1.1.0 syntax. The dialog ID, its starting entry ID and a
     * JavaScript object describing the dialog are passed together, for example:
     *
     * <pre>{@code
     * event.create('greeting', 'start', {
     *     title: 'Hello',
     *     allowClose: true,
     *     entries: {
     *         start: { speaker: 'Guide', text: 'Hello, @i!', next: 'end' },
     *         end: { text: 'See you.', endDialog: true }
     *     }
     * });
     * }</pre>
     *
     * <p>The definition is converted into the same builders used by
     * {@link #create(String)}, so both syntaxes may be mixed freely in one registry event.
     * The returned builder can still be adjusted with 1.0.0 methods if needed.</p>
     */
    public DialogSequenceBuilder create(String id, String startEntryId, Object definition) {
        String checkedId = DialogText.requireNonBlank(id, "Dialog ID");
        if (this.builders.containsKey(checkedId)) {
            throw new IllegalArgumentException("KubeJS dialog '" + checkedId + "' is already registered in this DialogEvents.registry event.");
        }
        String checkedStartId = DialogText.requireNonBlank(startEntryId, "Start entry ID");
        DialogSequenceBuilder builder = new DialogSequenceBuilder(checkedId);
        DialogDefinitionReader.apply(builder, checkedStartId, definition);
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
