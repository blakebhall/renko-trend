package com.rabbitholecapital.renkotrend.adapter;

import com.google.gson.*;
import java.lang.reflect.Type;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.ZoneOffset;

public class ZonedDateTimeUtcAdapter implements JsonSerializer<ZonedDateTime>, JsonDeserializer<ZonedDateTime> {

    // Use ISO-8601 formatter (e.g. 2025-10-03T15:30:00Z)
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_INSTANT;

    @Override
    public JsonElement serialize(ZonedDateTime src, Type typeOfSrc, JsonSerializationContext context) {
        // Always convert to UTC before serializing
        return new JsonPrimitive(src.withZoneSameInstant(ZoneOffset.UTC).toInstant().toString());
    }

    @Override
    public ZonedDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {
        // Parse as UTC
        return ZonedDateTime.parse(json.getAsString(), DateTimeFormatter.ISO_INSTANT.withZone(ZoneOffset.UTC));
    }
}
