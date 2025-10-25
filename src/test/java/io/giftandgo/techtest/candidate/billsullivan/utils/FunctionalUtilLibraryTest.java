package io.giftandgo.techtest.candidate.billsullivan.utils;

import org.junit.jupiter.api.Test;

import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH;
import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.STRING_NULL_OR_BLANK;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class FunctionalUtilLibraryTest {

    // TODO: time permitting Bill, change this for a ParameterizedTest with CsvSource with 2 params, the string and the true/false outcome as a pair.
    // TODO: so the assertEquals() has been chosen specifically so this can be passed in from the @CsvSource
    @Test
    void successNullOrBlankString() {
        assertEquals(true, STRING_NULL_OR_BLANK.test(""));
        assertEquals(true, STRING_NULL_OR_BLANK.test(null));
        assertEquals(true, STRING_NULL_OR_BLANK.test("     "));
        assertEquals(false, STRING_NULL_OR_BLANK.test("A"));
    }

    // TODO: time permitting Bill, change this for a ParameterizedTest with CsvSource with 2 params, the string and the true/false outcome as a pair.
    // TODO: so the assertEquals() has been chosen specifically so this can be passed in from the @CsvSource
    @Test
    void success2() {
        assertEquals(true, SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH.test(new String[]{"one","two","three"}, 3));
        assertEquals(true, SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH.test(new String[]{"one","two","three","four", "five", "six"}, 6));
        assertEquals(true, SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH.test(new String[]{}, 0));
        assertEquals(false, SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH.test(null, 0));

        assertEquals(false, SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH.test(new String[]{"one","two","three"}, 6));
    }
}
