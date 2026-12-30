package tests;
import dto.Board;
import dto.BoardToCreateDTO;
import dto.BoardToUpdateDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import steps.BoardStepsDelete;
import steps.BoardStepsGet;
import steps.BoardStepsPost;
import steps.BoardStepsPut;
import utils.Utils;
import java.util.List;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

public class PutBoardTests {
    private static final BoardStepsPost BOARD_STEPS_POST = new BoardStepsPost();
    private static final BoardStepsDelete BOARD_STEPS_DELETE = new BoardStepsDelete();
    private static final BoardStepsPut BOARD_STEPS_PUT = new BoardStepsPut();
    private static final BoardStepsGet BOARD_STEPS_GET = new BoardStepsGet();
    private static final String INVALID_NAME_MESSAGE = "invalid value for name";
    private static final String NOT_FOUND_MESSAGE = "The requested resource was not found.";
    private static final String INVALID_ID_MESSAGE = "invalid id";
    private static final int MAX_NAME_LENGTH = 16384;
    private static final int MIN_NAME_LENGTH = 1;
    private static final int DEFAULT_NAME_LENGTH = 10;
    private static final int DEFAULT_ID_LENGTH = 24;
    private String boardIdToCleanUp;

    @AfterEach
    void cleanUpBoard() {
        if (boardIdToCleanUp != null) {
            BOARD_STEPS_DELETE.deleteABoard(boardIdToCleanUp);
        }
    }

    static List<Arguments> invalidIds() {
        return List.of(
                arguments(named("too short ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH-1)), INVALID_ID_MESSAGE),
                arguments(named("too long ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH+1)), INVALID_ID_MESSAGE),
                arguments(named("not appropriate symbols in ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH)), INVALID_ID_MESSAGE),
                arguments(named("blank ID", " "),  INVALID_ID_MESSAGE));
    }

    static List<Arguments> validBoards() {
        return List.of(
                arguments(named("default name", new BoardToUpdateDTO(Utils.generateRandomStringWithLength(DEFAULT_NAME_LENGTH)))),
                arguments(named("min length name", new BoardToUpdateDTO(Utils.generateRandomStringWithLength(MIN_NAME_LENGTH)))),
                arguments(named("max length name", new BoardToUpdateDTO(Utils.generateRandomStringWithLength(MAX_NAME_LENGTH)))));
    }

    static List<Arguments> invalidBoards() {
        return List.of(
                arguments(named("empty name", new BoardToUpdateDTO("")), INVALID_NAME_MESSAGE),
                arguments(named("too long name", new BoardToUpdateDTO(Utils.generateRandomStringWithLength(MAX_NAME_LENGTH + 1))), INVALID_NAME_MESSAGE),
                arguments(named("blank name", new BoardToUpdateDTO("  ")), INVALID_NAME_MESSAGE));
    }

    @DisplayName("Board name is changed to a valid name")
    @ParameterizedTest(name = "{0}")
    @MethodSource("validBoards")
    void testBoardNameIsChanged(final BoardToUpdateDTO boardToUpdate) {
        final Board boardCreated = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        boardIdToCleanUp = boardCreated.getId();
        BOARD_STEPS_PUT.putABoardById(boardCreated.getId(), boardToUpdate);
        final Board boardReceived = BOARD_STEPS_GET.getBoardById(boardCreated.getId());
        BOARD_STEPS_PUT.checkBoardIsChanged(boardReceived, boardCreated.getId(), boardToUpdate);
    }

    @DisplayName("Board is not updated when the ID is invalid")
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidIds")
    void testBoardIsNotChangedWithInvalidId(final String invalidId, final String expectedMessage) {
        final BoardToUpdateDTO boardToUpdate = new BoardToUpdateDTO(Utils.generateRandomStringWithLength(DEFAULT_NAME_LENGTH));
        BOARD_STEPS_PUT.checkBoardIsNotChangedBecauseOfId(invalidId, boardToUpdate, expectedMessage);
    }

    @DisplayName("Board name is not changed to an invalid name")
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidBoards")
    void testBoardIsNotChangedWithInvalidName(final BoardToUpdateDTO invalidBoard, final String expectedMessage) {
        final Board boardCreated = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        boardIdToCleanUp = boardCreated.getId();
        BOARD_STEPS_PUT.checkBoardIsNotChangedBecauseOfName(boardCreated.getId(), invalidBoard, expectedMessage);
        final Board boardReceived = BOARD_STEPS_GET.getBoardById(boardCreated.getId());
        BOARD_STEPS_GET.checkBoardMatches(boardReceived, boardCreated);
    }

    @DisplayName("Updating a non-existing board returns 404 Not Found")
    @Test
    void testNonExistingBoardIsNotFound() {
        final BoardToUpdateDTO boardToUpdate = new BoardToUpdateDTO(Utils.generateRandomStringWithLength(DEFAULT_NAME_LENGTH));
        BOARD_STEPS_PUT.checkBoardIsNotFound(Utils.getRandomBoardId(), boardToUpdate, NOT_FOUND_MESSAGE);
    }

    @DisplayName("Board name is not changed without authorization")
    @Test
    void testBoardIsNotChangedWithoutAuthorization() {
        final Board boardCreated = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        boardIdToCleanUp = boardCreated.getId();
        final BoardToUpdateDTO boardToUpdate = new BoardToUpdateDTO(Utils.generateRandomStringWithLength(DEFAULT_NAME_LENGTH));
        BOARD_STEPS_PUT.checkUnauthorizedPut(boardCreated.getId(), boardToUpdate);
        final Board boardReceived = BOARD_STEPS_GET.getBoardById(boardCreated.getId());
        BOARD_STEPS_GET.checkBoardMatches(boardReceived, boardCreated);
    }
}
