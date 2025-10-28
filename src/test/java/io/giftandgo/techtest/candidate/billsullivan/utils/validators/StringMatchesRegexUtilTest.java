package io.giftandgo.techtest.candidate.billsullivan.utils.validators;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

public class StringMatchesRegexUtilTest {

    private static final String INVALID_REGEX_CONST = "\\d\\d\\d\\d\\d\\d";
    private static final String VALID_REGEX_CONST = "\\d[A-Z]\\d[A-Z]\\d\\d";

    private Predicate<String> stringMatchesRegexUtil = null;

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            "NULL"
            ""
            "     "
    """)
    void nullOrEmptyInputString(String inputParamToBeParsed) {
        // given
        stringMatchesRegexUtil = new StringMatchesRegexUtil(VALID_REGEX_CONST);
        // when+then
        assertThat(stringMatchesRegexUtil.test(inputParamToBeParsed)).isFalse();
    }

    @Test
    void invalidRegexExpression() {
        // given
        stringMatchesRegexUtil = new StringMatchesRegexUtil(INVALID_REGEX_CONST);
        // when + then
        assertThat(stringMatchesRegexUtil.test("1D1X12")).isFalse();
    }

    @Test
    void validStringInvalidFormatForRegexMatch() {
        // given
        stringMatchesRegexUtil = new StringMatchesRegexUtil(VALID_REGEX_CONST);
        // when + then
        assertThat(stringMatchesRegexUtil.test("1a1b111")).isFalse();
    }

    @Test
    void validStringValidFormatForRegexMatch() {
        // given
        stringMatchesRegexUtil = new StringMatchesRegexUtil(VALID_REGEX_CONST);
        // when + then
        assertThat(stringMatchesRegexUtil.test("1D1X11")).isTrue();
    }
}
