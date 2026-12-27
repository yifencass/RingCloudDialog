package top.ringcloud.dialog.integration.kubejs;

import com.google.gson.JsonElement;
import java.util.ArrayList;
import top.ringcloud.dialog.model.DialogOption;

/**
 * Builder for one option of a dialogue entry. Returned by
 * {@link DialogEntryBuilder#option(Object, String)}.
 */
public final class DialogOptionBuilder {
    private final DialogOption option;

    DialogOptionBuilder(JsonElement text, String targetId) {
        this.option = new DialogOption();
        this.option.setText(DialogText.json(text));
        this.option.setTargetId(DialogText.requireNonBlank(targetId, "Option target"));
    }

    /**
     * Adds a command executed by the speaking entity (or the player when no entity speaker is set)
     * after this option is chosen. May be called multiple times.
     */
    public DialogOptionBuilder command(String command) {
        if (this.option.getCommand() == null) {
            this.option.setCommand(new ArrayList<>());
        }
        this.option.getCommand().add(DialogText.requireNonBlank(command, "Option command"));
        return this;
    }

    /**
     * Adds several commands at once. Each command is stored as written (no leading slash).
     */
    public DialogOptionBuilder commands(String... commands) {
        if (commands != null) {
            for (String command : commands) {
                command(command);
            }
        }
        return this;
    }

    /**
     * Sets the server-side visibility command tested with the player as executor and a result of 1.
     */
    public DialogOptionBuilder visibilityCommand(String command) {
        this.option.setVisibilityCommand(DialogText.requireNonBlank(command, "Option visibility command"));
        return this;
    }

    DialogOption build() {
        return this.option;
    }

    String getTargetId() {
        return this.option.getTargetId();
    }
}
