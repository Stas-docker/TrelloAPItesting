package steps;

import core.BaseTestClass;
import core.BoardApi;
import dto.Board;
import org.testng.Assert;
import retrofit2.Response;
import utils.ResponseParser;

import java.net.HttpURLConnection;

public class BoardStepsGet {
    private final BaseTestClass baseTestClass = new BaseTestClass();
    private final BoardApi authenticatedApi = baseTestClass.getAuthenticatedApi();
    private final BoardApi unauthenticatedApi = baseTestClass.getUnauthenticatedApi();

    public Board getBoardById(final String boardId) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.getBoard(boardId));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_OK);
        return response.body();
    }

    public void checkBoardMatches(final Board boardReturned, final Board boardCreated) {
        Assert.assertEquals(boardReturned.getId(), boardCreated.getId());
        Assert.assertEquals(boardReturned.getName(), boardCreated.getName());
    }

    public void checkBoardIsNotFound(final String nonExistingId, final String expectedMessage) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.getBoard(nonExistingId));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_NOT_FOUND);
        Assert.assertEquals(ResponseParser.getErrorBody(response), expectedMessage);
    }

    public void checkBoardIsNotReturned(final String notAnId, final String expectedMessage) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.getBoard(notAnId));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_BAD_REQUEST);
        Assert.assertEquals(ResponseParser.getErrorBody(response), expectedMessage);
    }

    public void checkUnauthorizedGetRequest(final String boardId) {
        final Response<Board> response = baseTestClass.executeRequest(unauthenticatedApi.getBoard(boardId));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_UNAUTHORIZED);
    }
}
