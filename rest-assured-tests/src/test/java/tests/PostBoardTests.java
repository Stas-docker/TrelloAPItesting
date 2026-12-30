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
import steps.BoardStepsPost;
import java.util.List;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

public class PostBoardTests {
    private static final BoardStepsPost BOARD_STEPS_POST = new BoardStepsPost();
    private static final String INVALID_NAME_MESSAGE = "invalid value for name";
    private static final String INVALID_ORGANIZATION_MESSAGE = "unauthorized org access";
    private static final BoardStepsDelete BOARD_STEPS_DELETE = new BoardStepsDelete();
    private String boardIdToCleanUp;

    @AfterEach
    void cleanUpBoard() {
        if (boardIdToCleanUp != null) {
            BOARD_STEPS_DELETE.deleteABoard(boardIdToCleanUp);
        }
    }

    static List<Arguments> validBoards() {
        return List.of(
                arguments(named("default name", BoardToCreateDTO.validBoard())),
                arguments(named("min length name", BoardToCreateDTO.boardWithMinLengthName())),
                arguments(named("max length name", BoardToCreateDTO.boardWithMaxLengthName())));
    }

    static List<Arguments> invalidBoards() {
        return List.of(
                arguments(named("empty name", BoardToCreateDTO.boardWithEmptyName()), INVALID_NAME_MESSAGE),
                arguments(named("too long name", BoardToCreateDTO.boardWithTooLongName()), INVALID_NAME_MESSAGE),
                arguments(named("blank name", BoardToCreateDTO.defaultBoard().name("  ").build()), INVALID_NAME_MESSAGE),
                arguments(named("null name", BoardToCreateDTO.defaultBoard().name(null).build()), INVALID_NAME_MESSAGE));
    }

    @DisplayName("Board is created with a valid name")
    @ParameterizedTest(name = "{0}")
    @MethodSource("validBoards")
    void testBoardIsCreated(final BoardToCreateDTO boardToCreate) {
        final Board createdBoard = BOARD_STEPS_POST.createABoard(boardToCreate);
        boardIdToCleanUp = createdBoard.getId();
        BOARD_STEPS_POST.checkBoardMatchesRequest(createdBoard, boardToCreate);
    }

    @DisplayName("Board is not created with an invalid name")
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidBoards")
    void testBoardIsNotCreated(final BoardToCreateDTO invalidBoard, final String expectedMessage) {
        BOARD_STEPS_POST.checkBoardIsNotCreated(invalidBoard, expectedMessage);
    }

    @DisplayName("Board is not created without authorization")
    @Test
    void testBoardIsNotCreatedWithoutAuthorization() {
        BOARD_STEPS_POST.checkBoardIsNotCreatedWithoutAuthorization(BoardToCreateDTO.validBoard());
    }

    @DisplayName("Board is not created in an invalid organization")
    @Test
    void testBoardIsNotCreatedBecauseOfInvalidOrganization() {
        final BoardToCreateDTO boardToCreate = BoardToCreateDTO.defaultBoard()
                .idOrganization("invalidId").build();
        BOARD_STEPS_POST.checkBoardIsNotCreatedInInvalidOrganization(boardToCreate, INVALID_ORGANIZATION_MESSAGE);
    }
}
