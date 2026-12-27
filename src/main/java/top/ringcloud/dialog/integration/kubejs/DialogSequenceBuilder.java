package top.ringcloud.dialog.integration.kubejs;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import top.ringcloud.dialog.model.DialogEntry;
import top.ringcloud.dialog.model.DialogSequence;

/**
 * Chainable builder for a complete dialogue returned by
 * {@link DialogRegistryKubeEvent#create(String)}.
 */
public final class DialogSequenceBuilder {
    private final String id;
    private String title;
    private String description;
    private String startId;
    private Boolean allowClose;
    private final List<DialogEntryBuilder> entries = new ArrayList<>();
    private final Map<String, DialogEntryBuilder> entriesById = new LinkedHashMap<>();

    DialogSequenceBuilder(String id) {
        this.id = id;
    }

    /** Dialog title shown by the history/selection UI. */
    public DialogSequenceBuilder title(String title) {
        this.title = title;
        return this;
    }

    /** Optional description. */
    public DialogSequenceBuilder description(String description) {
        this.description = description;
        return this;
    }

    /** Entry ID to start at. If omitted, the first added entry is used. */
    public DialogSequenceBuilder start(String entryId) {
        this.startId = DialogText.requireNonBlank(entryId, "Start entry ID");
        return this;
    }

    /** Whether the player may close this dialogue; defaults to false. */
    public DialogSequenceBuilder allowClose(boolean allowClose) {
        this.allowClose = allowClose;
        return this;
    }

    public DialogSequenceBuilder allowClose() {
        return allowClose(true);
    }

    /**
     * Adds an entry and returns its builder for chaining. Entry IDs must be unique within this dialogue.
     */
    public DialogEntryBuilder addEntry(String entryId) {
        String checkedId = DialogText.requireNonBlank(entryId, "Entry ID");
        if (this.entriesById.containsKey(checkedId)) {
            throw new IllegalArgumentException("Dialog '" + this.id + "' already contains an entry with ID '" + checkedId + "'.");
        }
        DialogEntryBuilder builder = new DialogEntryBuilder(checkedId);
        this.entries.add(builder);
        this.entriesById.put(checkedId, builder);
        return builder;
    }

    DialogSequence build() {
        if (this.entries.isEmpty()) {
            throw new IllegalArgumentException("Dialog '" + this.id + "' must contain at least one entry.");
        }
        String effectiveStartId = this.startId != null ? this.startId : this.entries.get(0).getId();
        if (!this.entriesById.containsKey(effectiveStartId)) {
            throw new IllegalArgumentException("Dialog '" + this.id + "' start entry '" + effectiveStartId + "' does not exist.");
        }
        for (DialogEntryBuilder entry : this.entries) {
            entry.validateReferences(this.entriesById);
        }

        DialogEntry[] builtEntries = new DialogEntry[this.entries.size()];
        for (int i = 0; i < builtEntries.length; i++) {
            builtEntries[i] = this.entries.get(i).build();
        }

        DialogSequence sequence = new DialogSequence();
        sequence.setId(this.id);
        sequence.setTitle(this.title);
        sequence.setDescription(this.description);
        sequence.setStartId(effectiveStartId);
        sequence.setAllowClose(this.allowClose);
        sequence.setEntries(builtEntries);
        return sequence;
    }
}
