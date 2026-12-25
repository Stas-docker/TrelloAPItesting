package dto;

import utils.ConfigReader;
import utils.Utils;

public class BoardToCreateDTO {
    private static final int MIN_NAME_LENGTH = 1;
    private static final int MAX_NAME_LENGTH = 16384;

    private static final String DEFAULT_ID_ORGANIZATION = ConfigReader.getValue("idOrganization");
    private static final String DEFAULT_NAME_PREFIX = "Board-";
    private static final int DEFAULT_NAME_SUFFIX_LENGTH = 10;

    private final String name;
    private final String idOrganization;

    private BoardToCreateDTO(final Builder builder) {
        this.name = builder.name;
        this.idOrganization = builder.idOrganization;
    }

    public static Builder defaultBoard() {
        return new Builder()
                .name(DEFAULT_NAME_PREFIX + Utils.generateRandomStringWithLength(DEFAULT_NAME_SUFFIX_LENGTH))
                .idOrganization(DEFAULT_ID_ORGANIZATION);
    }

    public static BoardToCreateDTO validBoard() {
        return defaultBoard().build();
    }

    public static BoardToCreateDTO boardWithEmptyName() {
        return defaultBoard().nameWithLength(MIN_NAME_LENGTH - 1).build();
    }

    public static BoardToCreateDTO boardWithMinLengthName() {
        return defaultBoard().nameWithLength(MIN_NAME_LENGTH).build();
    }

    public static BoardToCreateDTO boardWithMaxLengthName() {
        return defaultBoard().nameWithLength(MAX_NAME_LENGTH).build();
    }

    public static BoardToCreateDTO boardWithTooLongName() {
        return defaultBoard().nameWithLength(MAX_NAME_LENGTH + 1).build();
    }

    public String getName() {
        return name;
    }

    public String getIdOrganization() {
        return idOrganization;
    }

    public static class Builder {
        private String name;
        private String idOrganization;

        private Builder() {
        }

        public Builder name(final String name) {
            this.name = name;
            return this;
        }

        public Builder nameWithLength(final int length) {
            this.name = Utils.generateRandomStringWithLength(length);
            return this;
        }

        public Builder idOrganization(final String idOrganization) {
            this.idOrganization = idOrganization;
            return this;
        }

        public BoardToCreateDTO build() {
            return new BoardToCreateDTO(this);
        }
    }
}