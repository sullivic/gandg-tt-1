package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

public class AverageSpeedOrTopSpeedParserTest {

    private static final AverageSpeedOrTopSpeedParser AVERAGE_SPEED_OR_TOP_PARSER = new AverageSpeedOrTopSpeedParserImpl();

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
    void nullOrEmptyStringFailedForAverageSpeed(String inputParamToBeParsed) {

        // 1st+2nd+3rd] given+when
        boolean averageSpeedStatus = AVERAGE_SPEED_OR_TOP_PARSER.processAverageSpeed(inputParamToBeParsed);
        // 1st+2nd+3rd] then
        assertThat(averageSpeedStatus).isFalse();
    }

    @Test
    void validStringButInvalidStringFormatFailedForAverageSpeed() {
        // given+when
        assertThatThrownBy(() -> AVERAGE_SPEED_OR_TOP_PARSER.processAverageSpeed("34.__5566")).isInstanceOf(ValidationFailedException.class).hasMessageContaining("For input string: \"34.__5566\"");
    }

    @Test
    void validStringAndValidStringFormatSuccessForAverageSpeed() {
        // given+when
        boolean averageSpeedStatusValidStringFormat = AVERAGE_SPEED_OR_TOP_PARSER.processAverageSpeed("34.5566");
        // then
        assertThat(averageSpeedStatusValidStringFormat).isTrue();
    }


    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
    void nullOrEmptyStringFailedForTopSpeed(String inputStringToBeParsed) {

        // 1st+2nd+3rd] given+when
        assertThatThrownBy(() -> AVERAGE_SPEED_OR_TOP_PARSER.processTopSpeed(inputStringToBeParsed)).isInstanceOf(ValidationFailedException.class).hasMessage("Top Speed Parsing, returned empty content. cannot process.");
    }

    @Test
    void validStringButInvalidFloatFormatFailedForTopSpeed() {
        // given+when
        assertThatThrownBy(() -> AVERAGE_SPEED_OR_TOP_PARSER.processTopSpeed("34.__5566")).isInstanceOf(ValidationFailedException.class).hasMessageContaining("For input string: \"34.__5566\"");
    }

    @Test
    void validStringAndValidFloatFormatSuccessForTopSpeed() {
        // given+when
        Float topSpeedValidStringFormat = AVERAGE_SPEED_OR_TOP_PARSER.processTopSpeed("34.5566");
        // then
        assertThat(topSpeedValidStringFormat).isNotNull();
    }
}
