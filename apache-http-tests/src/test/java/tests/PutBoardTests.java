package tests;
import dto.Board;
import dto.BoardToCreateDTO;
import dto.BoardToUpdateDTO;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import steps.BoardStepsDelete;
import steps.BoardStepsGet;
import steps.BoardStepsPost;
import steps.BoardStepsPut;
import utils.Utils;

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

    @AfterMethod(alwaysRun = true)
    public void cleanUpBoard() {
        if (boardIdToCleanUp != null) {
            final String boardId = boardIdToCleanUp;
            boardIdToCleanUp = null;
            BOARD_STEPS_DELETE.deleteABoard(boardId);
        }
    }

    @DataProvider
    public static Object[][] invalidIds() {
        return new Object[][]{
                {"too short ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH-1), INVALID_ID_MESSAGE},
                {"too long ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH+1), INVALID_ID_MESSAGE},
                {"not appropriate symbols in ID", Utils.generateRandomStringWithLength(DEFAULT_ID_LENGTH), INVALID_ID_MESSAGE},
                {"blank ID", " ", INVALID_ID_MESSAGE}
        };
    }

    @DataProvider
    public static Object[][] validBoards() {
        return new Object[][]{
                {"default name", new BoardToUpdateDTO(Utils.generateRandomStringWithLength(DEFAULT_NAME_LENGTH))},
                {"min length name", new BoardToUpdateDTO(Utils.generateRandomStringWithLength(MIN_NAME_LENGTH))},
                {"max length name", new BoardToUpdateDTO(Utils.generateRandomStringWithLength(MAX_NAME_LENGTH))}
        };
    }

    @DataProvider
    public static Object[][] invalidBoards() {
        return new Object[][]{
                {"empty name", new BoardToUpdateDTO(""), INVALID_NAME_MESSAGE},
                {"too long name", new BoardToUpdateDTO(Utils.generateRandomStringWithLength(MAX_NAME_LENGTH + 1)), INVALID_NAME_MESSAGE},
                {"blank name", new BoardToUpdateDTO("  "), INVALID_NAME_MESSAGE}
        };
    }

    @Test(description = "Board name is changed to a valid name", dataProvider = "validBoards")
    public void testBoardNameIsChanged(final String caseName, final BoardToUpdateDTO boardToUpdate) {
        final Board boardCreated = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        boardIdToCleanUp = boardCreated.getId();
        BOARD_STEPS_PUT.putABoardById(boardCreated.getId(), boardToUpdate);
        final Board boardReceived = BOARD_STEPS_GET.getBoardById(boardCreated.getId());
        BOARD_STEPS_PUT.checkBoardIsChanged(boardReceived, boardCreated.getId(), boardToUpdate);
    }

    @Test(description = "Board is not updated when the ID is invalid", dataProvider = "invalidIds")
    public void testBoardIsNotChangedWithInvalidId(final String caseName, final String invalidId, final String expectedMessage) {
        final BoardToUpdateDTO boardToUpdate = new BoardToUpdateDTO(Utils.generateRandomStringWithLength(DEFAULT_NAME_LENGTH));
        BOARD_STEPS_PUT.checkBoardIsNotChangedBecauseOfId(invalidId, boardToUpdate, expectedMessage);
    }

    @Test(description = "Board name is not changed to an invalid name", dataProvider = "invalidBoards")
    public void testBoardIsNotChangedWithInvalidName(final String caseName, final BoardToUpdateDTO invalidBoard, final String expectedMessage) {
        final Board boardCreated = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        boardIdToCleanUp = boardCreated.getId();
        BOARD_STEPS_PUT.checkBoardIsNotChangedBecauseOfName(boardCreated.getId(), invalidBoard, expectedMessage);
        final Board boardReceived = BOARD_STEPS_GET.getBoardById(boardCreated.getId());
        BOARD_STEPS_GET.checkBoardMatches(boardReceived, boardCreated);
    }

    @Test(description = "Updating a non-existing board returns 404 Not Found")
    public void testNonExistingBoardIsNotFound() {
        final BoardToUpdateDTO boardToUpdate = new BoardToUpdateDTO(Utils.generateRandomStringWithLength(DEFAULT_NAME_LENGTH));
        BOARD_STEPS_PUT.checkBoardIsNotFound(Utils.getRandomBoardId(), boardToUpdate, NOT_FOUND_MESSAGE);
    }

    @Test(description = "Board name is not changed without authorization")
    public void testBoardIsNotChangedWithoutAuthorization() {
        final Board boardCreated = BOARD_STEPS_POST.createABoard(BoardToCreateDTO.validBoard());
        boardIdToCleanUp = boardCreated.getId();
        final BoardToUpdateDTO boardToUpdate = new BoardToUpdateDTO(Utils.generateRandomStringWithLength(DEFAULT_NAME_LENGTH));
        BOARD_STEPS_PUT.checkUnauthorizedPut(boardCreated.getId(), boardToUpdate);
        final Board boardReceived = BOARD_STEPS_GET.getBoardById(boardCreated.getId());
        BOARD_STEPS_GET.checkBoardMatches(boardReceived, boardCreated);
    }
}
