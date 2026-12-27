package top.ringcloud.dialog.util;

import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 兼容 VNDialog 的两种命令写法：
 * {@code "command": "say hi"} 或 {@code "command": ["say hi", "give ..."]}。
 * 序列化时始终输出数组。
 */
public final class CommandListTypeAdapter extends TypeAdapter<List<String>> {
    @Override
    public void write(JsonWriter out, List<String> value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }
        out.beginArray();
        for (String command : value) {
            out.value(command);
        }
        out.endArray();
    }

    @Override
    public List<String> read(JsonReader in) throws IOException {
        JsonToken token = in.peek();
        if (token == JsonToken.NULL) {
            in.nextNull();
            return null;
        }

        List<String> commands = new ArrayList<>();
        if (token == JsonToken.BEGIN_ARRAY) {
            in.beginArray();
            while (in.hasNext()) {
                if (in.peek() == JsonToken.NULL) {
                    in.nextNull();
                    continue;
                }
                commands.add(in.nextString());
            }
            in.endArray();
            return commands;
        }
        if (token == JsonToken.STRING) {
            commands.add(in.nextString());
            return commands;
        }
        throw new JsonParseException("command 必须是字符串或字符串数组");
    }
}
