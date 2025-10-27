package io.giftandgo.techtest.candidate.billsullivan.utils;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH;
import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.STRING_NULL_OR_BLANK;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class FunctionalUtilLibraryTest {

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            "",      true
            "NULL",  true
            "     ", true
            "A",     false
    """)
    void nullOrBlankString(String inputParamIsNullOrBlank, boolean expected) {
        assertEquals(expected, STRING_NULL_OR_BLANK.test(inputParamIsNullOrBlank));
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            "one,two,three", 3, true
            "one,two,three,four,five,six", 6, true
            "", 0, true
            "NULL", 0, false
            "one,two,three", 6, false
    """)
    void splitUpByDelimiterValidateCorrectLengthTokens(String inputRawString, int expectedNumberOfTokensAfterSplitting, boolean expected) {

        String[] predicateInputParam = inputRawString == null ? null : inputRawString.isEmpty() ? new String[]{} : inputRawString.split(",");

        assertEquals(expected, SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH.test(predicateInputParam, expectedNumberOfTokensAfterSplitting));
    }
}
