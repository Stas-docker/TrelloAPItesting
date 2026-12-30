package core;

import org.apache.hc.client5.http.classic.methods.*;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.net.PercentCodec;
import utils.ConfigReader;
import utils.OAuthorization;
import utils.Serializer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class BaseTestClass {
    private String buildUrl(final String path, final Object... pathParams) {
        String url = ConfigReader.getValue("baseUri") + path;
        if (pathParams.length != 0) {
            final String encodedId = PercentCodec.encode(String.valueOf(pathParams[0]), StandardCharsets.UTF_8);
            url = url.replace("{id}", encodedId);        }
        return url;
    }

    private ApiResponse executeRequest(final HttpUriRequestBase request) {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            return client.execute(request, response -> {
                return new ApiResponse(response.getCode(), EntityUtils.toString(response.getEntity()));
            });
        } catch (IOException e) {
            throw new RuntimeException("Request failed: " + request, e);
        }
    }

    private StringEntity createJsonEntity(final Object body) {
        return new StringEntity(Serializer.convertObjectToJson(body), ContentType.APPLICATION_JSON);
    }

    private ApiResponse executeAuthenticatedRequest(final HttpUriRequestBase request) {
        request.setHeader("Authorization", OAuthorization.getAuthorizationHeaderValue());
        return executeRequest(request);
    }

    public ApiResponse sendUnauthenticatedGetRequest(final String path, final Object... pathParams) {
        final HttpGet request = new HttpGet(buildUrl(path, pathParams));
        return executeRequest(request);
    }

    public ApiResponse sendAuthenticatedGetRequest(final String path, final Object... pathParams) {
        final HttpGet request = new HttpGet(buildUrl(path, pathParams));
        return executeAuthenticatedRequest(request);
    }

    public ApiResponse sendUnauthenticatedDeleteRequest(final String path, final Object... pathParams) {
        final HttpDelete request = new HttpDelete(buildUrl(path, pathParams));
        return executeRequest(request);
    }

    public ApiResponse sendAuthenticatedDeleteRequest(final String path, final Object... pathParams) {
        final HttpDelete request = new HttpDelete(buildUrl(path, pathParams));
        return executeAuthenticatedRequest(request);
    }

    public ApiResponse sendUnauthenticatedPostRequest(final String path, final Object body, final Object... pathParams) {
        final HttpPost request = new HttpPost(buildUrl(path, pathParams));
        request.setEntity(createJsonEntity(body));
        return executeRequest(request);
    }

    public ApiResponse sendAuthenticatedPostRequest(final String path, final Object body, final Object... pathParams) {
        final HttpPost request = new HttpPost(buildUrl(path, pathParams));
        request.setEntity(createJsonEntity(body));
        return executeAuthenticatedRequest(request);
    }

    public ApiResponse sendUnauthenticatedPutRequest(final String path, final Object body, final Object... pathParams) {
        final HttpPut request = new HttpPut(buildUrl(path, pathParams));
        request.setEntity(createJsonEntity(body));
        return executeRequest(request);
    }

    public ApiResponse sendAuthenticatedPutRequest(final String path, final Object body, final Object... pathParams) {
        final HttpPut request = new HttpPut(buildUrl(path, pathParams));
        request.setEntity(createJsonEntity(body));
        return executeAuthenticatedRequest(request);
    }
}

