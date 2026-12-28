package steps;

import core.ApiResponse;
import core.BaseTestClass;
import dto.Board;
import dto.BoardToCreateDTO;
import org.apache.hc.core5.http.HttpStatus;
import org.assertj.core.api.Assertions;
import utils.ConfigReader;
import utils.ResponseParser;


public class BoardStepsPost {
    private final BaseTestClass baseTestClass = new BaseTestClass();
    private static final String BOARD_PATH = ConfigReader.getValue("createABoardEndPoint");

    public Board createABoard(final BoardToCreateDTO boardToCreate) {
        final ApiResponse response = baseTestClass.sendAuthenticatedPostRequest(BOARD_PATH, boardToCreate);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_OK);
        return ResponseParser.convertResponseToBoardObject(response);
    }

    public void checkBoardMatchesRequest(final Board actualBoard, final BoardToCreateDTO expectedBoard) {
        Assertions.assertThat(actualBoard.getId()).isNotBlank();
        Assertions.assertThat(actualBoard.getName()).isEqualTo(expectedBoard.getName());
    }

    public void checkBoardIsNotCreated(final BoardToCreateDTO invalidBoard, final String expectedMessage) {
        final ApiResponse response = baseTestClass.sendAuthenticatedPostRequest(BOARD_PATH, invalidBoard);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_BAD_REQUEST);
        Assertions.assertThat(response.asString()).contains(expectedMessage);
    }

    public void checkBoardIsNotCreatedWithoutAuthorization(final BoardToCreateDTO board) {
        final ApiResponse response = baseTestClass.sendUnauthenticatedPostRequest(BOARD_PATH, board);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_UNAUTHORIZED);
    }

    public void checkBoardIsNotCreatedInInvalidOrganization(final BoardToCreateDTO board, final String expectedMessage) {
        final ApiResponse response = baseTestClass.sendAuthenticatedPostRequest(BOARD_PATH, board);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_UNAUTHORIZED);
        Assertions.assertThat(response.asString()).contains(expectedMessage);
    }
}
