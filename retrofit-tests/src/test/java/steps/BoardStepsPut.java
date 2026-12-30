package steps;

import core.BaseTestClass;
import core.BoardApi;
import dto.Board;
import dto.BoardToUpdateDTO;
import dto.ErrorResponse;
import org.testng.Assert;
import retrofit2.Response;
import utils.ResponseParser;

import java.net.HttpURLConnection;

public class BoardStepsPut {
    private final BaseTestClass baseTestClass = new BaseTestClass();
    private final BoardApi authenticatedApi = baseTestClass.getAuthenticatedApi();
    private final BoardApi unauthenticatedApi = baseTestClass.getUnauthenticatedApi();

    public Board putABoardById(final String boardId, final BoardToUpdateDTO newData) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.updateBoard(boardId, newData));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_OK);
        return response.body();
    }

    public void checkBoardIsChanged(final Board changedBoard, final String expectedId, final BoardToUpdateDTO newData) {
        Assert.assertEquals(changedBoard.getId(), expectedId);
        Assert.assertEquals(changedBoard.getName(), newData.getName());
    }

    public void checkBoardIsNotChangedBecauseOfId(final String boardId, final BoardToUpdateDTO newData, final String expectedMessage) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.updateBoard(boardId, newData));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_BAD_REQUEST);
        Assert.assertEquals(ResponseParser.getErrorBody(response), expectedMessage);
    }

    public void checkBoardIsNotChangedBecauseOfName(final String boardId, final BoardToUpdateDTO newData, final String expectedMessage) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.updateBoard(boardId, newData));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_BAD_REQUEST);
        final ErrorResponse errorResponse = ResponseParser.convertErrorBodyToJavaObject(response, ErrorResponse.class);
        Assert.assertEquals(errorResponse.getMessage(), expectedMessage);
    }

    public void checkBoardIsNotFound(final String nonExistingId, final BoardToUpdateDTO newData, final String expectedMessage) {
        final Response<Board> response = baseTestClass.executeRequest(authenticatedApi.updateBoard(nonExistingId, newData));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_NOT_FOUND);
        Assert.assertEquals(ResponseParser.getErrorBody(response), expectedMessage);
    }

    public void checkUnauthorizedPut(final String boardId, final BoardToUpdateDTO newData) {
        final Response<Board> response = baseTestClass.executeRequest(unauthenticatedApi.updateBoard(boardId, newData));
        Assert.assertEquals(response.code(), HttpURLConnection.HTTP_UNAUTHORIZED);
    }
}
