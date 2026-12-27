package top.ringcloud.dialog.integration.kubejs;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

/**
 * Helpers for accepting plain strings, KubeJS/Rhino text components and raw chat JSON
 * in the {@code DialogEvents} builder API.
 */
final class DialogText {
    private DialogText() {
    }

    static JsonElement string(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Dialog text cannot be null.");
        }
        return new JsonPrimitive(value);
    }

    static JsonElement component(Component value) {
        if (value == null) {
            throw new IllegalArgumentException("Dialog text component cannot be null.");
        }
        try {
            // Components such as KubeJS Text.gold(...) need a registry-aware serializer in 1.21.1.
            String json = Component.Serializer.toJson(value,
                    RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
            return JsonParser.parseString(json);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Unable to convert the dialog text component to JSON.", exception);
        }
    }

    static JsonElement json(JsonElement value) {
        if (value == null || value.isJsonNull()) {
            throw new IllegalArgumentException("Dialog text JSON cannot be null.");
        }
        return value.deepCopy();
    }

    /**
     * Resolves a value supplied by a script. A single {@code Object} parameter avoids Rhino
     * treating a JavaScript string as an ambiguous match between the Component and JSON overloads.
     */
    static JsonElement fromObject(Object value, String label) {
        if (value instanceof Component component) {
            return component(component);
        }
        if (value instanceof JsonElement json) {
            return json(json);
        }
        if (value instanceof CharSequence text) {
            return string(text.toString());
        }
        if (value == null) {
            throw new IllegalArgumentException(label + " cannot be null.");
        }
        throw new IllegalArgumentException(label + " must be a String, a text Component or a chat JSON element, not "
                + value.getClass().getName() + ".");
    }

    static String requireNonBlank(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " cannot be blank.");
        }
        return value.trim();
    }
}
