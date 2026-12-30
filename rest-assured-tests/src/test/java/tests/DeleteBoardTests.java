package tests;
import dto.Board;
import dto.BoardToCreateDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import steps.BoardStepsDelete;
import steps.BoardStepsPost;
import utils.Utils;
import java.util.List;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

public class DeleteBoardTests {
    private static final BoardStepsDelete BOARD_STEPS_DELETE = new BoardStepsDelete();
    private static final BoardStepsPost BOARD_STEPS_POST = new BoardStepsPost();
    private static final String INVALID_ID_MESSAGE = "invalid id";
    private static final String NOT_FOUND_MESSAGE = "The requested resource was not found.";
    private static final int DEFAULT_ID_LENGTH = 24;

    static List<Arguments> invalidIds() {
        return List.of(
                arguments(named("too short ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH - 1))),
                arguments(named("too long ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH + 1))),
                arguments(named("not appropriate symbols in ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH))),
                arguments(named("blank ID", " ")));
    }

    @DisplayName("Existing board is deleted and can no longer be found")
    @Test
    void testingBoardIsDeleted() {
        final Board board = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        BOARD_STEPS_DELETE.deleteABoard(board.getId());
        BOARD_STEPS_DELETE.checkBoardDoesNotExist(board.getId());
    }

    @DisplayName("Deleting a non-existing board returns 404 Not Found")
    @Test
    void testNonExistingBoardIsNotFound() {
        BOARD_STEPS_DELETE.checkBoardIsNotFound(Utils.getRandomBoardId(), NOT_FOUND_MESSAGE);
    }

    @DisplayName("Delete request with an invalid ID is rejected")
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidIds")
    void testBoardWithInvalidIdIsNotDeleted(final String invalidId) {
        BOARD_STEPS_DELETE.checkBoardIsNotDeleted(invalidId, INVALID_ID_MESSAGE);
    }

    @DisplayName("Board is not deleted without authorization")
    @Test
    void testBoardIsNotDeletedWithoutAuthorization() {
        final Board board = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        try {
            BOARD_STEPS_DELETE.checkUnauthorizedDelete(board.getId());
        } finally {
            BOARD_STEPS_DELETE.deleteABoard(board.getId());
        }
    }
}
