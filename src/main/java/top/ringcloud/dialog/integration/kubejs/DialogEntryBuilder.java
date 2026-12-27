package top.ringcloud.dialog.integration.kubejs;

import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;
import top.ringcloud.dialog.model.BackgroundAnimationType;
import top.ringcloud.dialog.model.BackgroundImageInfo;
import top.ringcloud.dialog.model.BackgroundRenderOption;
import top.ringcloud.dialog.model.DialogEntry;
import top.ringcloud.dialog.model.DialogOption;
import top.ringcloud.dialog.model.DisplayItemInfo;
import top.ringcloud.dialog.model.PortraitAnimationType;
import top.ringcloud.dialog.model.PortraitInfo;
import top.ringcloud.dialog.model.PortraitPosition;

/**
 * Chainable builder for one dialogue entry ({@code DialogEntry}).
 *
 * <p>Entry IDs are explicit so that {@code next} and option {@code target} links can be
 * validated when the script finishes registering dialogues.</p>
 */
public final class DialogEntryBuilder {
    private final String id;
    private JsonElement text;
    private JsonElement speaker;
    private String nextId;
    private Boolean allowSkip;
    private Boolean endDialog;
    private String audioPath;
    private String visibilityCommand;
    private final List<String> commands = new ArrayList<>();
    private final List<DialogOptionBuilder> options = new ArrayList<>();
    private final List<PortraitInfo> portraits = new ArrayList<>();
    private BackgroundImageInfo backgroundImage;
    private final List<DisplayItemInfo> displayItems = new ArrayList<>();

    DialogEntryBuilder(String id) {
        this.id = id;
    }

    String getId() {
        return this.id;
    }

    /**
     * Sets the main text. Accepts a plain string (literal component; {@code @i} is the player
     * name placeholder), a KubeJS/Minecraft component such as {@code Text.gold("Hello")}, or
     * raw chat JSON. A single {@code Object} parameter keeps JavaScript calls unambiguous in Rhino.
     */
    public DialogEntryBuilder text(Object text) {
        this.text = DialogText.fromObject(text, "Dialog text");
        return this;
    }

    /**
     * Sets the speaker display name. Accepts a plain string, a KubeJS/Minecraft component or
     * raw chat JSON.
     */
    public DialogEntryBuilder speaker(Object speaker) {
        this.speaker = DialogText.fromObject(speaker, "Speaker name");
        return this;
    }

    /** Explicit next entry ID. It must exist in the same dialogue; omit it to use the next entry in order. */
    public DialogEntryBuilder next(String nextId) {
        this.nextId = nextId == null ? null : DialogText.requireNonBlank(nextId, "Next entry ID");
        return this;
    }

    /** Whether Ctrl-skip is allowed for this entry. The server's global allowSkip config still applies. */
    public DialogEntryBuilder allowSkip(boolean allowSkip) {
        this.allowSkip = allowSkip;
        return this;
    }

    public DialogEntryBuilder allowSkip() {
        return allowSkip(true);
    }

    /** Ends the whole dialogue after this entry when true. */
    public DialogEntryBuilder endDialog(boolean endDialog) {
        this.endDialog = endDialog;
        return this;
    }

    public DialogEntryBuilder endDialog() {
        return endDialog(true);
    }

    /** Audio path relative to {@code RCDialog/audio/} (or a fallback sound event name); may omit {@code .ogg}. */
    public DialogEntryBuilder audio(String audioPath) {
        this.audioPath = DialogText.requireNonBlank(audioPath, "Audio path");
        return this;
    }

    /** Command that must return 1 for this entry to be visible to the player. */
    public DialogEntryBuilder visibilityCommand(String command) {
        this.visibilityCommand = DialogText.requireNonBlank(command, "Entry visibility command");
        return this;
    }

    /** Adds a command executed when this entry completes (without a leading slash). */
    public DialogEntryBuilder command(String command) {
        this.commands.add(DialogText.requireNonBlank(command, "Entry command"));
        return this;
    }

    /** Adds several commands executed when this entry completes. */
    public DialogEntryBuilder commands(String... commands) {
        if (commands != null) {
            for (String command : commands) {
                command(command);
            }
        }
        return this;
    }

    /**
     * Adds an option leading to another entry of this dialogue. The text accepts a plain string,
     * a KubeJS/Minecraft component or raw chat JSON.
     */
    public DialogOptionBuilder option(Object text, String targetId) {
        return addOption(DialogText.fromObject(text, "Option text"), targetId);
    }

    private DialogOptionBuilder addOption(JsonElement text, String targetId) {
        DialogOptionBuilder builder = new DialogOptionBuilder(text, targetId);
        this.options.add(builder);
        return builder;
    }

    /** Adds a portrait with defaults: position RIGHT, brightness 1.0, animation NONE, size 1.0. */
    public DialogEntryBuilder portrait(String path) {
        return portrait(path, "RIGHT", 1.0f, "NONE", 1.0f);
    }

    /** Adds a portrait at LEFT, CENTER or RIGHT (case-insensitive). */
    public DialogEntryBuilder portrait(String path, String position) {
        return portrait(path, position, 1.0f, "NONE", 1.0f);
    }

    /** Adds a portrait with a custom brightness (normally 0.0 to 1.0). */
    public DialogEntryBuilder portrait(String path, String position, float brightness) {
        return portrait(path, position, brightness, "NONE", 1.0f);
    }

    /** Adds a portrait with animation NONE, FADE_IN, SLIDE_IN_FROM_BOTTOM or BOUNCE. */
    public DialogEntryBuilder portrait(String path, String position, float brightness, String animationType) {
        return portrait(path, position, brightness, animationType, 1.0f);
    }

    /** Adds a portrait with all options. Size is clamped by the model to 0.0–5.0. */
    public DialogEntryBuilder portrait(String path, String position, float brightness, String animationType, float size) {
        String checkedPath = DialogText.requireNonBlank(path, "Portrait path");
        PortraitPosition checkedPosition = parseEnum(PortraitPosition.class, position, "portrait position");
        if (!Float.isFinite(brightness)) {
            throw new IllegalArgumentException("Portrait brightness must be a finite number.");
        }
        PortraitAnimationType checkedAnimation = parseEnum(PortraitAnimationType.class, animationType, "portrait animation type");
        this.portraits.add(new PortraitInfo(checkedPath, checkedPosition, brightness, checkedAnimation, size));
        return this;
    }

    /** Sets a background image with defaults: render option FILL and animation NONE. */
    public DialogEntryBuilder background(String path) {
        return background(path, "FILL", "NONE");
    }

    /** Sets a background image with render option FILL, FIT, STRETCH, TILE or CENTER. */
    public DialogEntryBuilder background(String path, String renderOption) {
        return background(path, renderOption, "NONE");
    }

    /** Sets a background image with render option and animation NONE or FADE_IN (case-insensitive). */
    public DialogEntryBuilder background(String path, String renderOption, String animationType) {
        String checkedPath = DialogText.requireNonBlank(path, "Background image path");
        BackgroundRenderOption checkedRenderOption = parseEnum(BackgroundRenderOption.class, renderOption, "background render option");
        BackgroundAnimationType checkedAnimation = parseEnum(BackgroundAnimationType.class, animationType, "background animation type");
        this.backgroundImage = new BackgroundImageInfo(checkedPath, checkedRenderOption, checkedAnimation);
        return this;
    }

    /** Shows an item above the dialogue box. */
    public DialogEntryBuilder displayItem(String itemId) {
        return displayItem(itemId, 1, null);
    }

    /** Shows an item stack above the dialogue box with the given count. */
    public DialogEntryBuilder displayItem(String itemId, int count) {
        return displayItem(itemId, count, null);
    }

    /**
     * Shows an item stack above the dialogue box. {@code nbt} is the SNBT string stored as
     * {@code minecraft:custom_data}, matching the {@code display_items[].nbt} JSON field.
     */
    public DialogEntryBuilder displayItem(String itemId, int count, String nbt) {
        String checkedItemId = DialogText.requireNonBlank(itemId, "Display item ID");
        if (count <= 0) {
            throw new IllegalArgumentException("Display item count must be greater than zero.");
        }
        String checkedNbt = nbt == null || nbt.isBlank() ? null : nbt;
        this.displayItems.add(new DisplayItemInfo(checkedItemId, count, checkedNbt));
        return this;
    }

    void validateReferences(Map<String, DialogEntryBuilder> entriesById) {
        if (this.nextId != null && !entriesById.containsKey(this.nextId)) {
            throw new IllegalArgumentException("Entry '" + this.id + "' points to unknown next entry '" + this.nextId + "'.");
        }
        for (DialogOptionBuilder option : this.options) {
            if (!entriesById.containsKey(option.getTargetId())) {
                throw new IllegalArgumentException("An option of entry '" + this.id
                        + "' points to unknown target entry '" + option.getTargetId() + "'.");
            }
        }
    }

    DialogEntry build() {
        DialogEntry entry = new DialogEntry();
        entry.setId(this.id);
        entry.setText(this.text);
        entry.setSpeaker(this.speaker);
        entry.setNextId(this.nextId);
        entry.setAllowSkip(this.allowSkip);
        entry.setEndDialog(this.endDialog);
        entry.setAudioPath(this.audioPath);
        entry.setVisibilityCommand(this.visibilityCommand);
        if (!this.commands.isEmpty()) {
            entry.setCommand(new ArrayList<>(this.commands));
        }
        if (!this.options.isEmpty()) {
            DialogOption[] builtOptions = new DialogOption[this.options.size()];
            for (int i = 0; i < builtOptions.length; i++) {
                builtOptions[i] = this.options.get(i).build();
            }
            entry.setOptions(builtOptions);
        }
        if (!this.portraits.isEmpty()) {
            entry.setPortraits(new ArrayList<>(this.portraits));
        }
        if (this.backgroundImage != null) {
            entry.setBackgroundImage(this.backgroundImage);
        }
        if (!this.displayItems.isEmpty()) {
            entry.setDisplayItems(new ArrayList<>(this.displayItems));
        }
        return entry;
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> enumType, String value, String label) {
        String normalized = DialogText.requireNonBlank(value, label)
                .toUpperCase(Locale.ROOT)
                .replace('-', '_')
                .replace(' ', '_');
        try {
            return Enum.valueOf(enumType, normalized);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown " + label + " '" + value + "'. Expected one of "
                    + Arrays.toString(enumType.getEnumConstants()) + ".", exception);
        }
    }
}
