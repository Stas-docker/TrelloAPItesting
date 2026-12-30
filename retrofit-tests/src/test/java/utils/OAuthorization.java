package utils;

public class OAuthorization {
    private static final String AUTH_HEADER_VALUE =
            String.format("OAuth oauth_consumer_key=\"%s\", oauth_token=\"%s\"",
                    ConfigReader.getValue("trello.key"),
                    ConfigReader.getValue("trello.token"));

    public static String getAuthorizationHeaderValue() {
        return AUTH_HEADER_VALUE;
    }
}
