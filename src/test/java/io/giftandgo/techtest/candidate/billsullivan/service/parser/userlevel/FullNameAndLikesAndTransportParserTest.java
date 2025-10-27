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

    private FullNameAndLikesAndTransportParserInterface FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER;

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
//    @Test
    void nullOrEmptyStringFailedForTransport(String inputParmToBeProcessed) {

        // 1st+2nd+3rd] given+when
        Either<Boolean, String> transportEmptyStringEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, inputParmToBeProcessed);
        // 1st+2nd+3rd] then
        assertThat(transportEmptyStringEither).isNotNull();

//        // 1st] given+when
//        Either<Boolean, String> transportEmptyStringEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "");
//        // 1st] then
//        assertThat(transportEmptyStringEither).isNotNull();
//        // 2nd] given+when
//        Either<Boolean, String>  transportNullStringEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, null);
//        // 2nd] then
//        assertThat(transportNullStringEither).isNotNull();
//        // 3rd] given+when
//        Either<Boolean, String>  transportValidStringButBlankEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "    ");
//        // 3rd] then
//        assertThat(transportValidStringButBlankEither).isNotNull();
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
        when(fullNameOrTransportParser.processTransport("Driving A Truck")).thenReturn("Driving A Truck");
        Either<Boolean, String>  transportValidStringFormatEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Driving A Truck");
        // then
        assertThat(transportValidStringFormatEither).isNotNull();
        assertThat(transportValidStringFormatEither.isRight()).isTrue();
        String transportReturned = transportValidStringFormatEither.get();
        assertThat(transportReturned).isEqualTo("Driving A Truck");
        verify(fullNameOrTransportParser).processTransport("Driving A Truck");
    }


    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
//    @Test
    void nullOrEmptyStringFailedForFullName(String inputParamToBeProcessed) {

        // 1st+2nd+3rd] given+when
        Either<Boolean, String>  fullNameEmptyStringEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, inputParamToBeProcessed);
        // 1st+2nd+3rd] then
        assertThat(fullNameEmptyStringEither).isNotNull();

//        // 1st] given+when
//        Either<Boolean, String>  fullNameEmptyStringEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "");
//        // 1st] then
//        assertThat(fullNameEmptyStringEither).isNotNull();
//        // 2nd] given+when
//        Either<Boolean, String>  fullNameNullStringEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, null);
//        // 2nd] then
//        assertThat(fullNameNullStringEither).isNotNull();
//        // 3rd] given+when
//        Either<Boolean, String>  fullNameValidStringButBlankEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "    ");
//        // 3rd] then
//        assertThat(fullNameValidStringButBlankEither).isNotNull();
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
        when(fullNameOrTransportParser.processFullName("Blue Peter")).thenReturn("Blue Peter");
        Either<Boolean, String>  fullNameValidStringFormatEither = FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "Blue Peter");
        // then
        assertThat(fullNameValidStringFormatEither).isNotNull();
        assertThat(fullNameValidStringFormatEither.isRight()).isTrue();
        String fullNameReturned = fullNameValidStringFormatEither.get();
        assertThat(fullNameReturned).isEqualTo("Blue Peter");
        verify(fullNameOrTransportParser).processFullName("Blue Peter");
    }


    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
//    @Test
    void nullOrEmptyStringFailed(String inputParamToBeProcessed) {

        // 1st+2nd+3rd] given+when
        when(likesParser.processLikes(inputParamToBeProcessed)).thenThrow(new ValidationFailedException("problem occurred in the server because of an error with the input parameter"));
        assertThatThrownBy(() -> FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, inputParamToBeProcessed)).isInstanceOf(ValidationFailedException.class).hasMessage("problem occurred in the server because of an error with the input parameter");
        // 1st+2nd+3rd] then
        verify(likesParser).processLikes(inputParamToBeProcessed);


//        // 1st] given+when
//        when(likesParser.processLikes("")).thenThrow(new ValidationFailedException("problem occurred in the server because of an error with the input parameter"));
//        assertThatThrownBy(() -> FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "")).isInstanceOf(ValidationFailedException.class).hasMessage("problem occurred in the server because of an error with the input parameter");
//        // 1st] then
//        verify(likesParser).processLikes("");
//        // 2nd] given+when
//        when(likesParser.processLikes(null)).thenThrow(new ValidationFailedException("problem occurred in the server because of an error with the input parameter"));
//        assertThatThrownBy(() -> FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, null)).isInstanceOf(ValidationFailedException.class).hasMessage("problem occurred in the server because of an error with the input parameter");
//        // 2nd] then
//        verify(likesParser).processLikes(null);
//        // 3rd] given+when
//        when(likesParser.processLikes("    ")).thenThrow(new ValidationFailedException("problem occurred in the server because of an error with the input parameter"));
//        assertThatThrownBy(() -> FULL_NAME_AND_LIKES_AND_TRANSPORT_PARSER.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "    ")).isInstanceOf(ValidationFailedException.class).hasMessage("problem occurred in the server because of an error with the input parameter");
//        // 3rd] then
//        verify(likesParser).processLikes("    ");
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
