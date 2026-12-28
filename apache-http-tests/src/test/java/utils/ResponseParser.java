package utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import core.ApiResponse;
import dto.Board;

public class ResponseParser {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static <T> T convertResponseToJavaObject(final ApiResponse response, final Class<T> responseClass) {
        final String responseBody = response.asString();
        try {
            return OBJECT_MAPPER.readValue(responseBody, responseClass);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse response: " + responseBody, e);
        }
    }

    public static Board convertResponseToBoardObject(final ApiResponse response) {
        return convertResponseToJavaObject(response, Board.class);
    }
}
