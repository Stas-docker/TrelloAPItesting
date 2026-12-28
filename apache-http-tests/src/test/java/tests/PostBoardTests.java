package tests;
import dto.Board;
import dto.BoardToCreateDTO;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import steps.BoardStepsDelete;
import steps.BoardStepsPost;

public class PostBoardTests {
    private static final BoardStepsPost BOARD_STEPS_POST = new BoardStepsPost();
    private static final String INVALID_NAME_MESSAGE = "invalid value for name";
    private static final String INVALID_ORGANIZATION_MESSAGE = "unauthorized org access";
    private static final BoardStepsDelete BOARD_STEPS_DELETE = new BoardStepsDelete();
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
    public static Object[][] validBoards() {
        return new Object[][]{
                {"default name", BoardToCreateDTO.validBoard()},
                {"min length name", BoardToCreateDTO.boardWithMinLengthName()},
                {"max length name", BoardToCreateDTO.boardWithMaxLengthName()}
        };
    }

    @DataProvider
    public static Object[][] invalidBoards() {
        return new Object[][]{
                {"empty name", BoardToCreateDTO.boardWithEmptyName(), INVALID_NAME_MESSAGE},
                {"too long name", BoardToCreateDTO.boardWithTooLongName(), INVALID_NAME_MESSAGE},
                {"blank name", BoardToCreateDTO.defaultBoard().name("  ").build(), INVALID_NAME_MESSAGE},
                {"null name", BoardToCreateDTO.defaultBoard().name(null).build(), INVALID_NAME_MESSAGE}
        };
    }

    @Test(description = "Board is created with a valid name", dataProvider = "validBoards")
    public void testBoardIsCreated(final String caseName, final BoardToCreateDTO boardToCreate) {
        final Board createdBoard = BOARD_STEPS_POST.createABoard(boardToCreate);
        boardIdToCleanUp = createdBoard.getId();
        BOARD_STEPS_POST.checkBoardMatchesRequest(createdBoard, boardToCreate);
    }

    @Test(description = "Board is not created with an invalid name", dataProvider = "invalidBoards")
    public void testBoardIsNotCreated(final String caseName, final BoardToCreateDTO invalidBoard, final String expectedMessage) {
        BOARD_STEPS_POST.checkBoardIsNotCreated(invalidBoard, expectedMessage);
    }

    @Test(description = "Board is not created without authorization")
    public void testBoardIsNotCreatedWithoutAuthorization() {
        BOARD_STEPS_POST.checkBoardIsNotCreatedWithoutAuthorization(BoardToCreateDTO.validBoard());
    }

    @Test(description = "Board is not created in an invalid organization")
    public void testBoardIsNotCreatedBecauseOfInvalidOrganization() {
        final BoardToCreateDTO boardToCreate = BoardToCreateDTO.defaultBoard()
                .idOrganization("invalidId").build();
        BOARD_STEPS_POST.checkBoardIsNotCreatedInInvalidOrganization(boardToCreate, INVALID_ORGANIZATION_MESSAGE);
    }
}
