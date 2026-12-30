package tests;
import dto.Board;
import dto.BoardToCreateDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import steps.BoardStepsDelete;
import steps.BoardStepsGet;
import steps.BoardStepsPost;
import utils.Utils;
import java.util.List;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

public class GetBoardTests {
    private static final BoardStepsDelete BOARD_STEPS_DELETE = new BoardStepsDelete();
    private  static final BoardStepsPost BOARD_STEPS_POST = new BoardStepsPost();
    private static final BoardStepsGet BOARD_STEPS_GET = new BoardStepsGet();
    private static final String INVALID_ID_MESSAGE = "invalid id";
    private static final String NOT_FOUND_MESSAGE = "The requested resource was not found.";
    private static final int DEFAULT_ID_LENGTH = 24;
    private String boardIdToCleanUp;

    static List<Arguments> invalidIds() {
        return List.of(
                arguments(named("too short ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH - 1))),
                arguments(named("too long ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH + 1))),
                arguments(named("not appropriate symbols in ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH))),
                arguments(named("blank ID", " ")));
    }

    @AfterEach
    void cleanUpBoard() {
        if (boardIdToCleanUp != null) {
            BOARD_STEPS_DELETE.deleteABoard(boardIdToCleanUp);
        }
    }

    @DisplayName("Existing board is returned by its ID")
    @Test
    void testingBoardIsReturned() {
        final Board createdBoard = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        boardIdToCleanUp = createdBoard.getId();
        final Board receivedBoard = BOARD_STEPS_GET.getBoardById(createdBoard.getId());
        BOARD_STEPS_GET.checkBoardMatches(receivedBoard, createdBoard);
    }

    @DisplayName("Board is not returned for an invalid ID")
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidIds")
    void testBoardWithInvalidIdIsNotReceived(final String notAnId) {
        BOARD_STEPS_GET.checkBoardIsNotReturned(notAnId, INVALID_ID_MESSAGE);
    }

    @DisplayName("Getting a non-existing board returns 404 Not Found")
    @Test
    void testNonExistingBoardIsNotFound() {
        BOARD_STEPS_GET.checkBoardIsNotFound(Utils.getRandomBoardId(), NOT_FOUND_MESSAGE);
    }

    @DisplayName("Board is not returned without authorization")
    @Test
    void testBoardIsNotReturnedWithoutAuthorization() {
        final Board board = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        boardIdToCleanUp = board.getId();
        BOARD_STEPS_GET.checkUnauthorizedGetRequest(board.getId());
    }
}
