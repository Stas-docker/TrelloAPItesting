package core;

import dto.Board;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import utils.OAuthorization;
import io.restassured.http.Header;
import io.restassured.response.Response;
import utils.ConfigReader;
import utils.ResponseParser;

import static io.restassured.RestAssured.given;

public class BaseTestClass {
    private static final RequestSpecification REQUEST_SPEC = new RequestSpecBuilder()
            .setBaseUri(ConfigReader.getValue("baseUri"))
            .addHeader("Authorization", OAuthorization.getAuthorizationHeader().getValue())
            .setContentType(ContentType.JSON)
            .addFilter(new AllureRestAssured())
            .build();

    public Response sendAuthenticatedGetRequest(final String path, final Object... pathParams) {
        return given()
                .spec(REQUEST_SPEC)
                .when()
                .get(path, pathParams);
    }

    public Response sendAuthenticatedPostRequest(final String path, final Object body, final Object... pathParams) {
        return given()
                .spec(REQUEST_SPEC)
                .body(body)
                .when()
                .post(path, pathParams);
    }

    public Response sendAuthenticatedPutRequest(final String path, final Object body, final Object... pathParams) {
        return given()
                .spec(REQUEST_SPEC)
                .body(body)
                .when()
                .put(path, pathParams);
    }

    public Response sendAuthenticatedDeleteRequest(final String path, final Object... pathParams) {
        return given()
                .spec(REQUEST_SPEC)
                .when()
                .delete(path, pathParams);
    }

    public Response sendUnauthenticatedPostRequest(final String path, final Object body, final Object... pathParams) {
        return given()
                .baseUri(ConfigReader.getValue("baseUri"))
                .contentType(ContentType.JSON)
                .filter(new AllureRestAssured())
                .body(body)
                .when()
                .post(path, pathParams);
    }

    public Response sendUnauthenticatedDeleteRequest(final String path, final Object... pathParams) {
        return given()
                .baseUri(ConfigReader.getValue("baseUri"))
                .contentType(ContentType.JSON)
                .filter(new AllureRestAssured())
                .when()
                .delete(path, pathParams);
    }

    public Response sendUnauthenticatedGetRequest(final String path, final Object... pathParams) {
        return given()
                .baseUri(ConfigReader.getValue("baseUri"))
                .contentType(ContentType.JSON)
                .filter(new AllureRestAssured())
                .when()
                .get(path, pathParams);
    }

    public Response sendUnauthenticatedPutRequest(final String path, final Object body, final Object... pathParams) {
        return given()
                .baseUri(ConfigReader.getValue("baseUri"))
                .contentType(ContentType.JSON)
                .filter(new AllureRestAssured())
                .body(body)
                .when()
                .put(path, pathParams);
    }
}
