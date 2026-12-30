package dto;

public class BoardToUpdateDTO {
    private final String name;

    public BoardToUpdateDTO(final String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
