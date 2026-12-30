package utils;

import org.apache.commons.lang3.RandomStringUtils;

import java.util.concurrent.ThreadLocalRandom;

public class Utils {
    private static final int BOARD_ID_LENGTH = 24;
    private static final String HEX_CHARS = "0123456789abcdef";

    public static String generateRandomStringWithLength(int length) {
        return RandomStringUtils.secure().nextAlphanumeric(length);
    }

    public static String getRandomBoardId() {
        return RandomStringUtils.secure().next(BOARD_ID_LENGTH, HEX_CHARS);
    }
}
