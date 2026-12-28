package utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Serializer {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static String convertObjectToJson(final Object object) {
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize the object: " + object.getClass().getSimpleName(), e);
        }
    }
}
