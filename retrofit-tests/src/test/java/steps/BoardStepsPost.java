package steps;

import core.BaseTestClass;
import core.BoardApi;
import dto.Board;
import dto.BoardToCreateDTO;
import org.testng.Assert;
import retrofit2.Response;
import utils.ResponseParser;

import java.net.HttpURLConnection;

public class BoardStepsPost {
    private final BaseTestClass baseTestClass = new BaseTestClass();
    private final BoardApi authenticatedApi = baseTestClass.getAuthenticatedApi();
    private final BoardApi unauthenticatedApi = baseTestClass.getUnauthenticatedApi();

    public Board createABoard(final BoardToCreateDTO boardToCreate) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.createBoard(boardToCreate));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_OK);
        return response.body();
    }

    public void checkBoardMatchesRequest(final Board actualBoard, final BoardToCreateDTO expectedBoard) {
        Assert.assertNotNull(actualBoard.getId(), "Board id is null");
        Assert.assertFalse(actualBoard.getId().isBlank(), "Board id is blank");
        Assert.assertEquals(actualBoard.getName(), expectedBoard.getName());
    }

    public void checkBoardIsNotCreated(final BoardToCreateDTO invalidBoard, final String expectedMessage) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.createBoard(invalidBoard));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_BAD_REQUEST);
        checkErrorBodyContains(response, expectedMessage);
    }

    public void checkBoardIsNotCreatedWithoutAuthorization(final BoardToCreateDTO board) {
        final Response<Board> response = baseTestClass.executeRequest(unauthenticatedApi.createBoard(board));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_UNAUTHORIZED);
    }

    public void checkBoardIsNotCreatedInInvalidOrganization(final BoardToCreateDTO board, final String expectedMessage) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.createBoard(board));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_UNAUTHORIZED);
        checkErrorBodyContains(response, expectedMessage);
    }

    private void checkErrorBodyContains(final Response<?> response, final String expectedMessage) {
        final String errorBody = ResponseParser.getErrorBody(response);
        Assert.assertTrue(errorBody.contains(expectedMessage),
                "Expected error body to contain '" + expectedMessage + "', but was: " + errorBody);
    }
}
