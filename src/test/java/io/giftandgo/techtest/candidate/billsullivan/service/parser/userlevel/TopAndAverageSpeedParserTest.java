package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.AverageSpeedOrTopSpeedParserImpl;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.TopOrAverageSpeedSelector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import io.vavr.control.Either;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class TopAndAverageSpeedParserTest {

    @Mock
    private AverageSpeedOrTopSpeedParserImpl averageSpeedOrTopSpeedParser;

    private TopAndAverageSpeedParserInterface TOP_AND_AVERAGE_SPEED_PARSER;

    @BeforeEach
    public void setup() {
        TOP_AND_AVERAGE_SPEED_PARSER = new TopAndAverageSpeedParserImpl(averageSpeedOrTopSpeedParser);
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
//    @Test
    void nullOrEmptyStringFailedForAverageSpeed(String inputParamToBeProcessed) {

        // 1st+2nd+3rd] given+when
        Either<Boolean, Float> averageSpeedEmptyString = TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed(inputParamToBeProcessed, TopOrAverageSpeedSelector.AVERAGE_SPEED);
        // 1st+2nd+3rd] then
        assertThat(averageSpeedEmptyString).isNotNull();
        assertThat(averageSpeedEmptyString.isLeft()).isTrue();
        assertThat(averageSpeedEmptyString.getLeft()).isFalse();

//        // 1st] given+when
//        Either<Boolean, Float> averageSpeedEmptyString = TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed("", TopOrAverageSpeedSelector.AVERAGE_SPEED);
//        // 1st] then
//        assertThat(averageSpeedEmptyString).isNotNull();
//        assertThat(averageSpeedEmptyString.isLeft()).isTrue();
//        assertThat(averageSpeedEmptyString.getLeft()).isFalse();
//        // 2nd] given+when
//        Either<Boolean, Float> averageSpeedNullString = TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed(null, TopOrAverageSpeedSelector.AVERAGE_SPEED);
//        // 2nd] then
//        assertThat(averageSpeedNullString).isNotNull();
//        assertThat(averageSpeedNullString.isLeft()).isTrue();
//        assertThat(averageSpeedNullString.getLeft()).isFalse();
//        // 3rd] given+when
//        Either<Boolean, Float> averageSpeedValidStringButBlank = TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed("    ", TopOrAverageSpeedSelector.AVERAGE_SPEED);
//        // 3rd] then
//        assertThat(averageSpeedValidStringButBlank).isNotNull();
//        assertThat(averageSpeedValidStringButBlank.isLeft()).isTrue();
//        assertThat(averageSpeedValidStringButBlank.getLeft()).isFalse();
    }

    @Test
    void validStringButInvalidFloatFormatFailedForAverageSpeed() {
        // given+when
        Either<Boolean, Float> averageSpeedInvalidFloatFormat = TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed("34.__5566", TopOrAverageSpeedSelector.AVERAGE_SPEED);
        // then
        assertThat(averageSpeedInvalidFloatFormat).isNotNull();
        assertThat(averageSpeedInvalidFloatFormat.isLeft()).isTrue();
        assertThat(averageSpeedInvalidFloatFormat.getLeft()).isFalse();
    }

    @Test
    void validStringAndValidFloatFormatSuccessForAverageSpeed() {
        // given+when
        when(averageSpeedOrTopSpeedParser.processAverageSpeed("34.5566")).thenReturn(true);
        Either<Boolean, Float> averageSpeedValidFloatFormat = TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed("34.5566", TopOrAverageSpeedSelector.AVERAGE_SPEED);
        // then
        assertThat(averageSpeedValidFloatFormat).isNotNull();
        assertThat(averageSpeedValidFloatFormat.isLeft()).isTrue();
        assertThat(averageSpeedValidFloatFormat.getLeft()).isTrue();
        verify(averageSpeedOrTopSpeedParser).processAverageSpeed("34.5566");
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
//    @Test
    void nullOrEmptyStringFailedForTopSpeed(String inputParamToBeProcessed) {

        // 1st+2nd+3rd] given+when
        when(averageSpeedOrTopSpeedParser.processTopSpeed(inputParamToBeProcessed)).thenThrow(new ValidationFailedException("problem with input parameters"));
        assertThatThrownBy(() -> TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed(inputParamToBeProcessed, TopOrAverageSpeedSelector.TOP_SPEED)).isInstanceOf(ValidationFailedException.class).hasMessage("problem with input parameters");

//        // 1st] given+when
//        when(averageSpeedOrTopSpeedParser.processTopSpeed("")).thenThrow(new ValidationFailedException("problem with input parameters"));
//        assertThatThrownBy(() -> TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed("", TopOrAverageSpeedSelector.TOP_SPEED)).isInstanceOf(ValidationFailedException.class).hasMessage("problem with input parameters");
//        // 2nd] given+when
//        when(averageSpeedOrTopSpeedParser.processTopSpeed(null)).thenThrow(new ValidationFailedException("problem with input parameters"));
//        assertThatThrownBy(() -> TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed(null, TopOrAverageSpeedSelector.TOP_SPEED)).isInstanceOf(ValidationFailedException.class).hasMessage("problem with input parameters");
//        // 3rd] given+when
//        when(averageSpeedOrTopSpeedParser.processTopSpeed("    ")).thenThrow(new ValidationFailedException("problem with input parameters"));
//        assertThatThrownBy(() -> TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed("    ", TopOrAverageSpeedSelector.TOP_SPEED)).isInstanceOf(ValidationFailedException.class).hasMessage("problem with input parameters");
    }

    @Test
    void validStringButInvalidFloatFormatFailedForTopSpeed() {
        // given+when
        when(averageSpeedOrTopSpeedParser.processTopSpeed("34.__5566")).thenThrow(new ValidationFailedException("problem with input parameters"));
        assertThatThrownBy(() -> TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed("34.__5566", TopOrAverageSpeedSelector.TOP_SPEED)).isInstanceOf(ValidationFailedException.class).hasMessage("problem with input parameters");
    }

    @Test
    void validStringAndValidFloatFormatSuccessForTopSpeed() {
        // given+when
        when(averageSpeedOrTopSpeedParser.processTopSpeed("34.5566")).thenReturn(34.5566f);
        Either<Boolean, Float> topSpeedValidFloatFormat = TOP_AND_AVERAGE_SPEED_PARSER.processAverageOrTopSpeed("34.5566", TopOrAverageSpeedSelector.TOP_SPEED);
        // then
        assertThat(topSpeedValidFloatFormat).isNotNull();
        assertThat(topSpeedValidFloatFormat.isRight()).isTrue();
        assertThat(topSpeedValidFloatFormat.get()).isEqualTo(34.5566f);
        verify(averageSpeedOrTopSpeedParser).processTopSpeed("34.5566");
    }
}
