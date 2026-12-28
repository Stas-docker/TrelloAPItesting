package steps;
import core.ApiResponse;
import core.BaseTestClass;
import dto.Board;
import dto.BoardToUpdateDTO;
import dto.ErrorResponse;
import org.apache.hc.core5.http.HttpStatus;
import org.assertj.core.api.Assertions;
import utils.ConfigReader;
import utils.ResponseParser;

public class BoardStepsPut {
    private final BaseTestClass baseTestClass = new BaseTestClass();
    private static final String BOARD_PATH = ConfigReader.getValue("putABoardEndPoint");

    public Board putABoardById(final String boardId, final BoardToUpdateDTO newData) {
        final ApiResponse response = baseTestClass
                .sendAuthenticatedPutRequest(BOARD_PATH, newData, boardId);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_OK);
        return ResponseParser.convertResponseToBoardObject(response);
    }

    public void checkBoardIsChanged(final Board changedBoardFromResponse, final String expectedId, final BoardToUpdateDTO newData) {
        Assertions.assertThat(changedBoardFromResponse.getId()).isEqualTo(expectedId);
        Assertions.assertThat(changedBoardFromResponse.getName()).isEqualTo(newData.getName());
    }

    public void checkBoardIsNotChangedBecauseOfId(final String boardId, final BoardToUpdateDTO newData, final String expectedMessage) {
        final ApiResponse responseWithInvalidId = baseTestClass
                .sendAuthenticatedPutRequest(BOARD_PATH, newData, boardId);
        Assertions.assertThat(responseWithInvalidId.getStatusCode()).isEqualTo(HttpStatus.SC_BAD_REQUEST);
        Assertions.assertThat(responseWithInvalidId.asString()).isEqualTo(expectedMessage);
    }

    public void checkBoardIsNotChangedBecauseOfName(final String boardId, final BoardToUpdateDTO newData, final String expectedMessage) {
        final ApiResponse responseWithInvalidName = baseTestClass
                .sendAuthenticatedPutRequest(BOARD_PATH, newData, boardId);
        Assertions.assertThat(responseWithInvalidName.getStatusCode()).isEqualTo(HttpStatus.SC_BAD_REQUEST);
        final ErrorResponse errorResponse = ResponseParser.convertResponseToJavaObject(responseWithInvalidName, ErrorResponse.class);
        Assertions.assertThat(errorResponse.getMessage()).isEqualTo(expectedMessage);
    }

    public void checkBoardIsNotFound(final String nonexistingId, final BoardToUpdateDTO newData, final String expectedMessage) {
        final ApiResponse response = baseTestClass
                .sendAuthenticatedPutRequest(BOARD_PATH, newData, nonexistingId);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_NOT_FOUND);
        Assertions.assertThat(response.asString()).isEqualTo(expectedMessage);
    }

    public void checkUnauthorizedPut(final String boardId, final BoardToUpdateDTO newData) {
        final ApiResponse response = baseTestClass
                .sendUnauthenticatedPutRequest(BOARD_PATH, newData, boardId);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SC_UNAUTHORIZED);
    }
}
