package steps;

import core.ApiResponse;
import core.BaseTestClass;
import org.apache.hc.core5.http.HttpStatus;
import org.assertj.core.api.Assertions;
import dto.Board;
import utils.ConfigReader;
import utils.ResponseParser;

public class BoardStepsGet {
    private final BaseTestClass baseTestClass = new BaseTestClass();
    private static final String GET_BOARD_PATH = ConfigReader.getValue("getABoardEndPoint");

    public Board getBoardById(final String boardId) {
        final ApiResponse response = baseTestClass.sendAuthenticatedGetRequest(GET_BOARD_PATH, boardId);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_OK);
        return ResponseParser.convertResponseToBoardObject(response);
    }

    public void checkBoardMatches(final Board boardReturned, final Board boardCreated) {
        Assertions.assertThat(boardReturned.getId()).isEqualTo(boardCreated.getId());
        Assertions.assertThat(boardReturned.getName()).isEqualTo(boardCreated.getName());
    }

    public void checkBoardIsNotFound(final String unexistingBoardId, final String expectedMessage) {
        final ApiResponse response = baseTestClass.sendAuthenticatedGetRequest(GET_BOARD_PATH, unexistingBoardId);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_NOT_FOUND);
        Assertions.assertThat(response.asString()).isEqualTo(expectedMessage);
    }

    public void checkBoardIsNotReturned(final String notAnId, final String expectedMessage) {
        final ApiResponse response = baseTestClass.sendAuthenticatedGetRequest(GET_BOARD_PATH, notAnId);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_BAD_REQUEST);
        Assertions.assertThat(response.asString()).isEqualTo(expectedMessage);
    }

    public void checkUnauthorizedGetRequest(final String boardId) {
        final ApiResponse response = baseTestClass.sendUnauthenticatedGetRequest(GET_BOARD_PATH, boardId);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_UNAUTHORIZED);
    }
}
