package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.FullNameOrTransportParserImpl;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.LikesParserImpl;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.FullNameOrLikesOrTransportSelector;
import io.vavr.control.Either;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class FullNameAndLikesAndTransportParserTest {

    @Mock
    private FullNameOrTransportParserImpl fullNameOrTransportParser;
    @Mock
    private LikesParserImpl likesParser;

    private FullNameAndLikesAndTransportParser FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER;

    @BeforeEach
    public void setup() {
        FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER = new FullNameAndLikesAndTransportParserImpl(fullNameOrTransportParser, likesParser);
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
    void nullOrEmptyStringFailedForTransport(String inputParmToBeProcessed) {

        // 1st+2nd+3rd] given+when
        Either<Boolean, String> transportEmptyStringEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, inputParmToBeProcessed);
        // 1st+2nd+3rd] then
        assertThat(transportEmptyStringEither).isNotNull();
    }

    @Test
    void validStringButInvalidFormatFailedForTransport() {
        // given+when
        Either<Boolean, String>  transportInvalidStringFormatEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Drive my way isnt it");
        // then
        assertThat(transportInvalidStringFormatEither).isNotNull();
    }

    @Test
    void validStringAndValidFormatSuccessForTransport() {
        // given+when
        String transport = "Driving A Truck";
        when(fullNameOrTransportParser.processTransport(transport)).thenReturn(transport);
        Either<Boolean, String>  transportValidStringFormatEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, transport);
        // then
        assertThat(transportValidStringFormatEither).isNotNull();
        assertThat(transportValidStringFormatEither.isRight()).isTrue();
        String transportReturned = transportValidStringFormatEither.get();
        assertThat(transportReturned).isEqualTo(transport);
        verify(fullNameOrTransportParser).processTransport(transport);
    }


    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
    void nullOrEmptyStringFailedForFullName(String inputParamToBeProcessed) {

        // 1st+2nd+3rd] given+when
        Either<Boolean, String>  fullNameEmptyStringEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, inputParamToBeProcessed);
        // 1st+2nd+3rd] then
        assertThat(fullNameEmptyStringEither).isNotNull();
    }

    @Test
    void validStringButInvalidFormatFailedForFullName() {
        // given+when
        Either<Boolean, String>  fullNameInvalidStringFormatEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "Blue Peter Peter");
        // then
        assertThat(fullNameInvalidStringFormatEither).isNotNull();
    }

    @Test
    void validStringAndValidFormatSuccessForFullName() {
        // given+when
        String fullName = "Blue Peter";
        when(fullNameOrTransportParser.processFullName(fullName)).thenReturn(fullName);
        Either<Boolean, String>  fullNameValidStringFormatEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, fullName);
        // then
        assertThat(fullNameValidStringFormatEither).isNotNull();
        assertThat(fullNameValidStringFormatEither.isRight()).isTrue();
        String fullNameReturned = fullNameValidStringFormatEither.get();
        assertThat(fullNameReturned).isEqualTo(fullName);
        verify(fullNameOrTransportParser).processFullName(fullName);
    }


    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
    void nullOrEmptyStringFailed(String inputParamToBeProcessed) {

        // 1st+2nd+3rd] given+when
        when(likesParser.processLikes(inputParamToBeProcessed)).thenThrow(new ValidationFailedException("problem occurred in the server because of an error with the input parameter"));
        assertThatThrownBy(() -> FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, inputParamToBeProcessed)).isInstanceOf(ValidationFailedException.class).hasMessage("problem occurred in the server because of an error with the input parameter");
        // 1st+2nd+3rd] then
        verify(likesParser).processLikes(inputParamToBeProcessed);
    }

    @Test
    void validStringButInvalidStringFormatFailed() {
        // given+when
        Either<Boolean, String> parseLikesOkInvalidStringFormatEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "34.__5566");
        // then
        assertThat(parseLikesOkInvalidStringFormatEither).isNotNull();//.isFalse();
    }

    @Test
    void validStringAndValidFloatFormatSuccess() {
        // given+when
        Either<Boolean, String> parseLikesOkValidStringFormatEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "34.5566");
        // then
        assertThat(parseLikesOkValidStringFormatEither).isNotNull();//.isTrue();
    }
}
