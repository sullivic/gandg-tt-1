package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

public class AverageSpeedOrTopSpeedParserTest {

    private static final AverageSpeedOrTopSpeedParserInterface AVERAGE_SPEED_OR_TOP_PARSER = new AverageSpeedOrTopSpeedParserImpl();

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
//    @Test
    void nullOrEmptyStringFailedForAverageSpeed(String inputParamToBeParsed) {

        // 1st+2nd+3rd] given+when
        boolean averageSpeedStatus = AVERAGE_SPEED_OR_TOP_PARSER.processAverageSpeed(inputParamToBeParsed);
        // 1st+2nd+3rd] then
//        assertThat(averageSpeedStatusEmptyString).isNotNull();
        assertThat(averageSpeedStatus).isFalse();

//        // 1st] given+when
//        boolean averageSpeedStatusEmptyString = AVERAGE_SPEED_OR_TOP_PARSER.processAverageSpeed("");
//        // 1st] then
//        assertThat(averageSpeedStatusEmptyString).isNotNull();
//        // 2nd] given+when
//        boolean averageSpeedStatusNullString = AVERAGE_SPEED_OR_TOP_PARSER.processAverageSpeed(null);
//        // 2nd] then
//        assertThat(averageSpeedStatusNullString).isNotNull();
//        // 3rd] given+when
//        boolean averageSpeedStatusValidStringButBlank = AVERAGE_SPEED_OR_TOP_PARSER.processAverageSpeed("    ");
//        // 3rd] then
//        assertThat(averageSpeedStatusValidStringButBlank).isNotNull();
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
//        assertThat(averageSpeedStatusValidStringFormat).isNotNull();
        assertThat(averageSpeedStatusValidStringFormat).isTrue();
    }


    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
//    @Test
    void nullOrEmptyStringFailedForTopSpeed(String inputStringToBeParsed) {

        // 1st+2nd+3rd] given+when
        assertThatThrownBy(() -> AVERAGE_SPEED_OR_TOP_PARSER.processTopSpeed(inputStringToBeParsed)).isInstanceOf(ValidationFailedException.class).hasMessage("Top Speed Parsing, returned empty content. cannot process.");

//        // 1st] given+when
//        assertThatThrownBy(() -> AVERAGE_SPEED_OR_TOP_PARSER.processTopSpeed("")).isInstanceOf(ValidationFailedException.class).hasMessage("Top Speed Parsing, returned empty content. cannot process.");
//        // 2nd] given+when
//        assertThatThrownBy(() -> AVERAGE_SPEED_OR_TOP_PARSER.processTopSpeed(null)).isInstanceOf(ValidationFailedException.class).hasMessage("Top Speed Parsing, returned empty content. cannot process.");
//        // 3rd] given+when
//        assertThatThrownBy(() -> AVERAGE_SPEED_OR_TOP_PARSER.processTopSpeed("    ")).isInstanceOf(ValidationFailedException.class).hasMessageContaining("Top Speed Parsing, returned empty content. cannot process.");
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
