package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

public class IdCodeParserTest {

    private static final IdCodeParser ID_CODE_PARSER = new IdCodeParser("\\d[A-Z]\\d[A-z]\\d\\d", 6);

    @Test
    void nullOrEmptyStringFailed() {
        // 1st] given+when
        boolean parseIdCodeOkEmptyString = ID_CODE_PARSER.processIdCode("");
        // 1st] then
        assertThat(parseIdCodeOkEmptyString).isFalse();
        // 2nd] given+when
        boolean parseIdCodeOkNullString = ID_CODE_PARSER.processIdCode(null);
        // 2nd] then
        assertThat(parseIdCodeOkNullString).isFalse();
        // 3rd] given+when
        boolean parseIdCodeOkStringButBlank = ID_CODE_PARSER.processIdCode("    ");
        // 3rd] then
        assertThat(parseIdCodeOkStringButBlank).isFalse();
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
