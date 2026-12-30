package utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.ResponseBody;
import retrofit2.Response;

import java.io.IOException;

public class ResponseParser {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static String getErrorBody(final Response<?> response) {
        try (ResponseBody errorBody = response.errorBody()) {
            if (errorBody == null) {
                throw new IllegalStateException("Response has no error body, status code: " + response.code());
            }
            return errorBody.string();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read the error body", e);
        }
    }

    public static <T> T convertErrorBodyToJavaObject(final Response<?> response, final Class<T> errorClass) {
        final String errorBody = getErrorBody(response);
        try {
            return OBJECT_MAPPER.readValue(errorBody, errorClass);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse the error body: " + errorBody, e);
        }
    }
}
