package top.ringcloud.dialog.integration.kubejs;

import dev.latvian.mods.rhino.Undefined;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import top.ringcloud.dialog.model.DialogEntry;

/**
 * Reads the declarative dialogue definition accepted by
 * {@link DialogRegistryKubeEvent#create(String, String, Object)}.
 *
 * <p>JavaScript object literals arrive as {@code Map}s and arrays as {@code List}s in Rhino,
 * so this reader deliberately depends only on standard collection interfaces. Every value is
 * fed through the same 1.0.0 builders, which keeps validation and model behaviour identical
 * for both syntaxes.</p>
 */
final class DialogDefinitionReader {
    private DialogDefinitionReader() {
    }

    static void apply(DialogSequenceBuilder sequence, String startId, Object rawDefinition) {
        Map<?, ?> definition = object(rawDefinition, "Dialog definition");

        Object title = definition.get("title");
        if (present(title)) {
            sequence.title(string(title, "Dialog definition.title"));
        }
        Object description = definition.get("description");
        if (present(description)) {
            sequence.description(string(description, "Dialog definition.description"));
        }
        Object allowClose = definition.get("allowClose");
        if (present(allowClose)) {
            sequence.allowClose(bool(allowClose, "Dialog definition.allowClose"));
        }
        sequence.start(startId);

        Object rawEntries = definition.get("entries");
        if (!present(rawEntries)) {
            throw new IllegalArgumentException("Dialog definition requires an 'entries' object.");
        }
        Map<?, ?> entries = object(rawEntries, "Dialog definition.entries");
        if (entries.isEmpty()) {
            throw new IllegalArgumentException("Dialog definition.entries must contain at least one entry.");
        }
        for (Map.Entry<?, ?> entry : entries.entrySet()) {
            if (!(entry.getKey() instanceof CharSequence)) {
                throw new IllegalArgumentException("Entry IDs must be strings, got " + describe(entry.getKey()) + ".");
            }
            String entryId = DialogText.requireNonBlank(entry.getKey().toString(), "Entry ID");
            readEntry(sequence.addEntry(entryId), entryId, entry.getValue());
        }
    }

    private static void readEntry(DialogEntryBuilder builder, String entryId, Object rawEntry) {
        String where = "Entry '" + entryId + "'";
        Map<?, ?> entry = object(rawEntry, where);

        Object text = entry.get("text");
        if (present(text)) {
            builder.text(text);
        }
        Object speaker = entry.get("speaker");
        if (present(speaker)) {
            builder.speaker(speaker);
        }
        Object next = entry.get("next");
        if (present(next)) {
            builder.next(string(next, where + ".next"));
        }
        Object allowSkip = entry.get("allowSkip");
        if (present(allowSkip)) {
            builder.allowSkip(bool(allowSkip, where + ".allowSkip"));
        }
        Object end = firstPresent(entry, where, "endDialog", "end");
        if (present(end)) {
            builder.endDialog(bool(end, where + ".endDialog"));
        }
        Object audio = entry.get("audio");
        if (present(audio)) {
            builder.audio(string(audio, where + ".audio"));
        }
        Object visibility = entry.get("visibilityCommand");
        if (present(visibility)) {
            builder.visibilityCommand(string(visibility, where + ".visibilityCommand"));
        }
        addCommands(builder, entry, where);

        Object portraits = entry.get("portraits");
        if (present(portraits)) {
            int index = 0;
            for (Object portrait : many(portraits)) {
                addPortrait(builder, portrait, where + ".portraits[" + index++ + "]");
            }
        } else if (present(entry.get("portrait"))) {
            // The singular key accepts one portrait, including the positional [path, ...] form.
            addPortrait(builder, entry.get("portrait"), where + ".portrait");
        }
        Object background = firstPresent(entry, where, "background", "backgroundImage");
        if (present(background)) {
            addBackground(builder, background, where + ".background");
        }
        Object displayItems = entry.get("displayItems");
        if (present(displayItems)) {
            int index = 0;
            for (Object item : many(displayItems)) {
                addDisplayItem(builder, item, where + ".displayItems[" + index++ + "]");
            }
        } else if (present(entry.get("displayItem"))) {
            // The singular key accepts one item, including the positional [item, count, nbt] form.
            addDisplayItem(builder, entry.get("displayItem"), where + ".displayItem");
        }
        Object options = firstPresent(entry, where, "options", "option");
        if (present(options)) {
            int index = 0;
            for (Object option : many(options)) {
                addOption(builder, option, where + ".options[" + index++ + "]");
            }
        }
    }

    private static void addCommands(DialogEntryBuilder builder, Map<?, ?> entry, String where) {
        for (String key : List.of("command", "commands")) {
            Object value = entry.get(key);
            if (present(value)) {
                for (String command : strings(value, where + "." + key)) {
                    builder.command(command);
                }
            }
        }
    }

    private static void addPortrait(DialogEntryBuilder builder, Object rawPortrait, String where) {
        if (rawPortrait instanceof CharSequence) {
            builder.portrait(string(rawPortrait, where));
            return;
        }
        if (rawPortrait instanceof List<?> arguments) {
            List<String> values = new ArrayList<>();
            for (Object argument : arguments) {
                values.add(describe(argument));
            }
            // Positional lists are a convenience mirror of the 1.0.0 portrait(...) overloads.
            int size = arguments.size();
            if (size == 1) {
                builder.portrait(string(arguments.get(0), where + "[0]"));
            } else if (size == 2) {
                builder.portrait(string(arguments.get(0), where + "[0]"), string(arguments.get(1), where + "[1]"));
            } else if (size == 3) {
                builder.portrait(string(arguments.get(0), where + "[0]"), string(arguments.get(1), where + "[1]"),
                        decimal(arguments.get(2), where + "[2]"));
            } else if (size == 4) {
                builder.portrait(string(arguments.get(0), where + "[0]"), string(arguments.get(1), where + "[1]"),
                        decimal(arguments.get(2), where + "[2]"), string(arguments.get(3), where + "[3]"));
            } else if (size == 5) {
                builder.portrait(string(arguments.get(0), where + "[0]"), string(arguments.get(1), where + "[1]"),
                        decimal(arguments.get(2), where + "[2]"), string(arguments.get(3), where + "[3]"),
                        decimal(arguments.get(4), where + "[4]"));
            } else {
                throw new IllegalArgumentException(where + " positional form expects 1 to 5 values (path, position, "
                        + "brightness, animation, size), got " + size + ": " + values + ".");
            }
            return;
        }

        Map<?, ?> portrait = object(rawPortrait, where);
        String path = requiredString(portrait, where, "path", "file");
        String position = optionalString(portrait, where, "RIGHT", "position");
        float brightness = optionalDecimal(portrait, where, 1.0f, "brightness");
        String animation = optionalString(portrait, where, "NONE", "animation", "animationType");
        float size = optionalDecimal(portrait, where, 1.0f, "size");
        builder.portrait(path, position, brightness, animation, size);
    }

    private static void addBackground(DialogEntryBuilder builder, Object rawBackground, String where) {
        if (rawBackground instanceof CharSequence) {
            builder.background(string(rawBackground, where));
            return;
        }
        if (rawBackground instanceof List<?> arguments) {
            int size = arguments.size();
            if (size == 1) {
                builder.background(string(arguments.get(0), where + "[0]"));
            } else if (size == 2) {
                builder.background(string(arguments.get(0), where + "[0]"), string(arguments.get(1), where + "[1]"));
            } else if (size == 3) {
                builder.background(string(arguments.get(0), where + "[0]"), string(arguments.get(1), where + "[1]"),
                        string(arguments.get(2), where + "[2]"));
            } else {
                throw new IllegalArgumentException(where + " positional form expects 1 to 3 values (path, "
                        + "renderOption, animation), got " + size + ".");
            }
            return;
        }

        Map<?, ?> background = object(rawBackground, where);
        String path = requiredString(background, where, "path", "file");
        Object render = firstPresent(background, where, "renderOption", "render", "fit");
        String renderOption = present(render) ? string(render, where + ".renderOption") : "FILL";
        Object animation = firstPresent(background, where, "animation", "animationType");
        String animationType = present(animation) ? string(animation, where + ".animation") : "NONE";
        builder.background(path, renderOption, animationType);
    }

    private static void addDisplayItem(DialogEntryBuilder builder, Object rawItem, String where) {
        if (rawItem instanceof CharSequence) {
            builder.displayItem(string(rawItem, where));
            return;
        }
        if (rawItem instanceof List<?> arguments) {
            int size = arguments.size();
            if (size == 1) {
                builder.displayItem(string(arguments.get(0), where + "[0]"));
            } else if (size == 2) {
                builder.displayItem(string(arguments.get(0), where + "[0]"), integer(arguments.get(1), where + "[1]"));
            } else if (size == 3) {
                Object nbt = arguments.get(2);
                builder.displayItem(string(arguments.get(0), where + "[0]"), integer(arguments.get(1), where + "[1]"),
                        present(nbt) ? string(nbt, where + "[2]") : null);
            } else {
                throw new IllegalArgumentException(where + " positional form expects 1 to 3 values (item, count, nbt), "
                        + "got " + size + ".");
            }
            return;
        }

        Map<?, ?> item = object(rawItem, where);
        String itemId = requiredString(item, where, "item", "id");
        Object count = item.get("count");
        int itemCount = present(count) ? integer(count, where + ".count") : 1;
        Object nbt = item.get("nbt");
        builder.displayItem(itemId, itemCount, present(nbt) ? string(nbt, where + ".nbt") : null);
    }

    private static void addOption(DialogEntryBuilder builder, Object rawOption, String where) {
        Map<?, ?> option = object(rawOption, where);
        Object text = option.get("text");
        if (!present(text)) {
            throw new IllegalArgumentException(where + " requires 'text'.");
        }
        Object next = firstPresent(option, where, "next", "target");
        if (!present(next)) {
            throw new IllegalArgumentException(where + " requires 'next' (the target entry ID).");
        }
        DialogOptionBuilder optionBuilder = builder.option(text, string(next, where + ".next"));
        for (String key : List.of("command", "commands")) {
            Object value = option.get(key);
            if (present(value)) {
                for (String command : strings(value, where + "." + key)) {
                    optionBuilder.command(command);
                }
            }
        }
        Object visibility = option.get("visibilityCommand");
        if (present(visibility)) {
            optionBuilder.visibilityCommand(string(visibility, where + ".visibilityCommand"));
        }
    }

    private static Object firstPresent(Map<?, ?> map, String where, String... keys) {
        for (String key : keys) {
            Object value = map.get(key);
            if (present(value)) {
                return value;
            }
        }
        return null;
    }

    private static String requiredString(Map<?, ?> map, String where, String... keys) {
        Object value = firstPresent(map, where, keys);
        if (!present(value)) {
            throw new IllegalArgumentException(where + " requires '" + keys[0] + "'.");
        }
        return string(value, where + "." + keys[0]);
    }

    private static String optionalString(Map<?, ?> map, String where, String fallback, String... keys) {
        Object value = firstPresent(map, where, keys);
        return present(value) ? string(value, where + "." + keys[0]) : fallback;
    }

    private static float optionalDecimal(Map<?, ?> map, String where, float fallback, String... keys) {
        Object value = firstPresent(map, where, keys);
        return present(value) ? decimal(value, where + "." + keys[0]) : fallback;
    }

    private static List<?> many(Object value) {
        if (value instanceof List<?> list) {
            return list;
        }
        if (value != null && value.getClass().isArray()) {
            int length = Array.getLength(value);
            List<Object> list = new ArrayList<>(length);
            for (int i = 0; i < length; i++) {
                list.add(Array.get(value, i));
            }
            return list;
        }
        return List.of(value);
    }

    private static List<String> strings(Object value, String where) {
        List<String> result = new ArrayList<>();
        if (value instanceof CharSequence) {
            result.add(string(value, where));
            return result;
        }
        if (value instanceof List<?> list) {
            for (int i = 0; i < list.size(); i++) {
                result.add(string(list.get(i), where + "[" + i + "]"));
            }
            return result;
        }
        throw new IllegalArgumentException(where + " must be a command string or an array of command strings, got "
                + describe(value) + ".");
    }

    private static Map<?, ?> object(Object value, String where) {
        if (value instanceof Map<?, ?> map) {
            return map;
        }
        throw new IllegalArgumentException(where + " must be an object, got " + describe(value) + ".");
    }

    private static String string(Object value, String where) {
        if (value instanceof CharSequence text) {
            return text.toString();
        }
        throw new IllegalArgumentException(where + " must be a string, got " + describe(value) + ".");
    }

    private static boolean bool(Object value, String where) {
        if (value instanceof Boolean flag) {
            return flag;
        }
        throw new IllegalArgumentException(where + " must be true or false, got " + describe(value) + ".");
    }

    private static float decimal(Object value, String where) {
        if (value instanceof Number number) {
            double result = number.doubleValue();
            if (Double.isFinite(result) && Math.abs(result) <= Float.MAX_VALUE) {
                return (float) result;
            }
        }
        throw new IllegalArgumentException(where + " must be a finite number, got " + describe(value) + ".");
    }

    private static int integer(Object value, String where) {
        if (value instanceof Number number) {
            double result = number.doubleValue();
            if (Double.isFinite(result) && result == Math.rint(result)
                    && result >= Integer.MIN_VALUE && result <= Integer.MAX_VALUE) {
                return (int) result;
            }
        }
        throw new IllegalArgumentException(where + " must be a whole number, got " + describe(value) + ".");
    }

    private static boolean present(Object value) {
        return value != null && value != Undefined.INSTANCE;
    }

    private static String describe(Object value) {
        if (value == null || value == Undefined.INSTANCE) {
            return "nothing";
        }
        return value.getClass().getSimpleName() + " (" + value + ")";
    }
}
