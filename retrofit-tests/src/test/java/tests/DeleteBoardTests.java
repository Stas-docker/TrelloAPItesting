package tests;
import dto.Board;
import dto.BoardToCreateDTO;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import steps.BoardStepsDelete;
import steps.BoardStepsPost;
import utils.Utils;

public class DeleteBoardTests {
    private static final BoardStepsDelete BOARD_STEPS_DELETE = new BoardStepsDelete();
    private static final BoardStepsPost BOARD_STEPS_POST = new BoardStepsPost();
    private static final String INVALID_ID_MESSAGE = "invalid id";
    private static final String NOT_FOUND_MESSAGE = "The requested resource was not found.";
    private static final int DEFAULT_ID_LENGTH = 24;

    @DataProvider
    public static Object[][] invalidIds() {
        return new Object[][]{
                {"too short ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH - 1)},
                {"too long ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH + 1)},
                {"not appropriate symbols in ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH)},
                {"blank ID", " "}
        };
    }

    @Test(description = "Existing board is deleted and can no longer be found")
    public void testingBoardIsDeleted() {
        final Board board = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        BOARD_STEPS_DELETE.deleteABoard(board.getId());
        BOARD_STEPS_DELETE.checkBoardDoesNotExist(board.getId());
    }

    @Test(description = "Deleting a non-existing board returns 404 Not Found")
    public void testNonExistingBoardIsNotFound() {
        BOARD_STEPS_DELETE.checkBoardIsNotFound(Utils.getRandomBoardId(), NOT_FOUND_MESSAGE);
    }

    @Test(description = "Delete request with an invalid ID is rejected", dataProvider = "invalidIds")
    public void testBoardWithInvalidIdIsNotDeleted(final String caseName, final String invalidId) {
        BOARD_STEPS_DELETE.checkBoardIsNotDeleted(invalidId, INVALID_ID_MESSAGE);
    }

    @Test(description = "Board is not deleted without authorization")
    public void testBoardIsNotDeletedWithoutAuthorization() {
        final Board board = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        try {
            BOARD_STEPS_DELETE.checkUnauthorizedDelete(board.getId());
        } finally {
            BOARD_STEPS_DELETE.deleteABoard(board.getId());
        }
    }
}
