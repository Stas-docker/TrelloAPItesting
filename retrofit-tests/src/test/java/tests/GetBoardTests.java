package tests;
import dto.Board;
import dto.BoardToCreateDTO;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import steps.BoardStepsDelete;
import steps.BoardStepsGet;
import steps.BoardStepsPost;
import utils.Utils;

public class GetBoardTests {
    private static final BoardStepsDelete BOARD_STEPS_DELETE = new BoardStepsDelete();
    private  static final BoardStepsPost BOARD_STEPS_POST = new BoardStepsPost();
    private static final BoardStepsGet BOARD_STEPS_GET = new BoardStepsGet();
    private static final String INVALID_ID_MESSAGE = "invalid id";
    private static final String NOT_FOUND_MESSAGE = "The requested resource was not found.";
    private static final int DEFAULT_ID_LENGTH = 24;
    private String boardIdToCleanUp;

    @DataProvider
    public static Object[][] invalidIds() {
        return new Object[][]{
                {"too short ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH - 1)},
                {"too long ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH + 1)},
                {"not appropriate symbols in ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH)},
                {"blank ID", " "}
        };
    }

    @AfterMethod(alwaysRun = true)
    public void cleanUpBoard() {
        if (boardIdToCleanUp != null) {
            final String boardId = boardIdToCleanUp;
            boardIdToCleanUp = null;
            BOARD_STEPS_DELETE.deleteABoard(boardId);
        }
    }

    @Test(description = "Existing board is returned by its ID")
    public void testingBoardIsReturned() {
        final Board createdBoard = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        boardIdToCleanUp = createdBoard.getId();
        final Board receivedBoard = BOARD_STEPS_GET.getBoardById(createdBoard.getId());
        BOARD_STEPS_GET.checkBoardMatches(receivedBoard, createdBoard);
    }

    @Test(description = "Board is not returned for an invalid ID", dataProvider = "invalidIds")
    public void testBoardWithInvalidIdIsNotReceived(final String caseName, final String notAnId) {
        BOARD_STEPS_GET.checkBoardIsNotReturned(notAnId, INVALID_ID_MESSAGE);
    }

    @Test(description = "Getting a non-existing board returns 404 Not Found")
    public void testNonExistingBoardIsNotFound() {
        BOARD_STEPS_GET.checkBoardIsNotFound(Utils.getRandomBoardId(), NOT_FOUND_MESSAGE);
    }

    @Test(description = "Board is not returned without authorization")
    public void testBoardIsNotReturnedWithoutAuthorization() {
        final Board board = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        boardIdToCleanUp = board.getId();
        BOARD_STEPS_GET.checkUnauthorizedGetRequest(board.getId());
    }
}
