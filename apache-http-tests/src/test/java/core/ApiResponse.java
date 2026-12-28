package core;

public class ApiResponse {
    private final int statusCode;
    private final String responseBody;

    public ApiResponse(final int statusCode, final String responseBody) {
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String asString() {
        return responseBody;
    }
}
