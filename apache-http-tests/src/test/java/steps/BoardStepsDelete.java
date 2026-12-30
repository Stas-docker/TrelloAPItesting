package steps;
import core.ApiResponse;
import core.BaseTestClass;
import org.apache.hc.core5.http.HttpStatus;
import org.assertj.core.api.Assertions;
import utils.ConfigReader;

public class BoardStepsDelete {
    private final BaseTestClass baseTestClass = new BaseTestClass();
    private static final String BOARD_PATH = ConfigReader.getValue("deleteABoardEndPoint");
    private static final String GET_BOARD_PATH = ConfigReader.getValue("getABoardEndPoint");

    public void deleteABoard(final String boardID) {
        final ApiResponse response = baseTestClass.sendAuthenticatedDeleteRequest(BOARD_PATH, boardID);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_OK);
    }

    public void checkBoardDoesNotExist(final String boardId) {
        final ApiResponse response = baseTestClass.sendAuthenticatedGetRequest(GET_BOARD_PATH, boardId);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_NOT_FOUND);
    }

        public void checkBoardIsNotDeleted(final String notAnId, final String expectedMessage) {
            final ApiResponse response = baseTestClass.sendAuthenticatedDeleteRequest(BOARD_PATH, notAnId);
            Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_BAD_REQUEST);
            Assertions.assertThat(response.asString()).isEqualTo(expectedMessage);
    }

    public void checkBoardIsNotFound(final String nonExistingId, final String expectedMessage) {
        final ApiResponse response = baseTestClass.sendAuthenticatedDeleteRequest(BOARD_PATH, nonExistingId);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_NOT_FOUND);
        Assertions.assertThat(response.asString()).isEqualTo(expectedMessage);
    }

    public void checkUnauthorizedDelete(final String boardId) {
        final ApiResponse response = baseTestClass.sendUnauthenticatedDeleteRequest(BOARD_PATH, boardId);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_UNAUTHORIZED);
    }
}
