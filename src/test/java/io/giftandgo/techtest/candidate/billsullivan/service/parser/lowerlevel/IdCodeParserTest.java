package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

public class IdCodeParserTest {

    private static final IdCodeParser ID_CODE_PARSER = new IdCodeParserImpl("\\d[A-Z]\\d[A-z]\\d\\d", 6);

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
    void nullOrEmptyStringFailed(String inputParamToBeParsed) {

        // 1st+2nd+3rd] given+when
        boolean parseIdCodeOk = ID_CODE_PARSER.processIdCode(inputParamToBeParsed);
        // 1st+2nd+3rd] then
        assertThat(parseIdCodeOk).isFalse();
    }

    @Test
    void validStringButInvalidStringFormatFailed() {
        // given+when
        boolean parseIdCodeOkInvalidStringFormat = ID_CODE_PARSER.processIdCode("1D1X1234");
        // then
        assertThat(parseIdCodeOkInvalidStringFormat).isFalse();
    }

    @Test
    void validStringAndValidFloatFormatSuccess() {
        // given+when
        boolean parseIdCodeOkValidStringFormat = ID_CODE_PARSER.processIdCode("1D1X33");
        // then
        assertThat(parseIdCodeOkValidStringFormat).isTrue();
    }
}
