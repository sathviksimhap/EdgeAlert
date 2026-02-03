package com.example.smartalarm.data.local.converters;

import androidx.room.TypeConverter;
import com.example.smartalarm.domain.logic.LogicNode;
import com.example.smartalarm.domain.logic.OperatorNode;
import com.example.smartalarm.domain.logic.TriggerNode;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;

public class LogicNodeConverter {

    private static Gson gson;

    static {
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(LogicNode.class, new InterfaceAdapter());
        gson = builder.create();
    }

    @TypeConverter
    public static String fromLogicNode(LogicNode node) {
        return gson.toJson(node, LogicNode.class);
    }

    @TypeConverter
    public static LogicNode toLogicNode(String json) {
        return gson.fromJson(json, LogicNode.class);
    }

    // Custom adapter to handle Interface polymorphism in Gson
    private static class InterfaceAdapter implements JsonSerializer<LogicNode>, JsonDeserializer<LogicNode> {
        @Override
        public JsonElement serialize(LogicNode src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject wrapper = new JsonObject();
            wrapper.addProperty("type", src.getClass().getName());
            wrapper.add("data", context.serialize(src));
            return wrapper;
        }

        @Override
        public LogicNode deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            JsonObject wrapper = json.getAsJsonObject();
            JsonElement typeElem = wrapper.get("type");
            JsonElement dataElem = wrapper.get("data");
            
            if (typeElem == null || dataElem == null) {
                throw new JsonParseException("Invalid LogicNode JSON");
            }

            String typeName = typeElem.getAsString();
            try {
                Class<?> clazz = Class.forName(typeName);
                return context.deserialize(dataElem, clazz);
            } catch (ClassNotFoundException e) {
                throw new JsonParseException("Unknown type: " + typeName);
            }
        }
    }
}
