package steps;

import core.BaseTestClass;
import core.BoardApi;
import dto.Board;
import org.testng.Assert;
import retrofit2.Response;
import utils.ResponseParser;

import java.net.HttpURLConnection;

public class BoardStepsDelete {
    private final BaseTestClass baseTestClass = new BaseTestClass();
    private final BoardApi authenticatedApi = baseTestClass.getAuthenticatedApi();
    private final BoardApi unauthenticatedApi = baseTestClass.getUnauthenticatedApi();

    public void deleteABoard(final String boardId) {
        final Response<Void> response = baseTestClass.executeRequest(authenticatedApi.deleteBoard(boardId));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_OK);
    }

    public void checkBoardDoesNotExist(final String boardId) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.getBoard(boardId));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_NOT_FOUND);
    }

    public void checkBoardIsNotDeleted(final String notAnId, final String expectedMessage) {
        final Response<Void> response = baseTestClass.executeRequest(authenticatedApi.deleteBoard(notAnId));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_BAD_REQUEST);
        Assert.assertEquals(ResponseParser.getErrorBody(response), expectedMessage);
    }

    public void checkBoardIsNotFound(final String nonExistingId, final String expectedMessage) {
        final Response<Void> response = baseTestClass.executeRequest(authenticatedApi.deleteBoard(nonExistingId));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_NOT_FOUND);
        Assert.assertEquals(ResponseParser.getErrorBody(response), expectedMessage);
    }

    public void checkUnauthorizedDelete(final String boardId) {
        final Response<Void> response = baseTestClass.executeRequest(unauthenticatedApi.deleteBoard(boardId));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_UNAUTHORIZED);
    }
}
