package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

public class FullNameOrTransportParserTest {
    private static final FullNameOrTransportParserInterface FULLNAME_OR_TRANSPORT_PARSER = new FullNameOrTransportParserImpl(" ", 2, 3);

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
//    @Test
    void nullOrEmptyStringFailedForTransport(String inputParamToBeParsed) {

        // 1st+2nd+3rd] given+when
        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processTransport(inputParamToBeParsed)).isInstanceOf(ValidationFailedException.class).hasMessage("Transport Parsing, returned empty content. cannot process.");

//        // 1st] given+when
//        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processTransport("")).isInstanceOf(ValidationFailedException.class).hasMessage("Transport Parsing, returned empty content. cannot process.");
//        // 2nd] given+when
//        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processTransport(null)).isInstanceOf(ValidationFailedException.class).hasMessage("Transport Parsing, returned empty content. cannot process.");
//        // 3rd] given+when
//        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processTransport("    ")).isInstanceOf(ValidationFailedException.class).hasMessage("Transport Parsing, returned empty content. cannot process.");
    }

    @Test
    void validStringButInvalidFormatFailedForTransport() {
        // given+when
        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processTransport("Drive my way isnt it")).isInstanceOf(ValidationFailedException.class).hasMessage("Transport Parsing, returned empty content. cannot process.");
    }

    @Test
    void validStringAndValidFormatSuccessForTransport() {
        // given+when
        String transportValidStringFormat = FULLNAME_OR_TRANSPORT_PARSER.processTransport("Driving A Truck");
        // then
        assertThat(transportValidStringFormat).isNotNull().isEqualTo("Driving A Truck");
    }


    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
//    @Test
    void nullOrEmptyStringFailedForFullName(String inputParamToBeParsed) {

        // 1st] given+when
        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processFullName(inputParamToBeParsed)).isInstanceOf(ValidationFailedException.class).hasMessage("Full Name Parsing, returned empty content. cannot process.");

//        // 1st] given+when
//        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processFullName("")).isInstanceOf(ValidationFailedException.class).hasMessage("Full Name Parsing, returned empty content. cannot process.");
//        // 2nd] given+when
//        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processFullName(null)).isInstanceOf(ValidationFailedException.class).hasMessage("Full Name Parsing, returned empty content. cannot process.");
//        // 3rd] given+when
//        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processFullName("    ")).isInstanceOf(ValidationFailedException.class).hasMessage("Full Name Parsing, returned empty content. cannot process.");
    }

    @Test
    void validStringButInvalidFormatFailedForFullName() {
        // given+when
        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processFullName("Blue Peter Peter")).isInstanceOf(ValidationFailedException.class).hasMessage("Full Name Parsing, returned empty content. cannot process.");
    }

    @Test
    void validStringAndValidFormatSuccessForFullName() {
        // given+when
        String fullNameValidStringFormat = FULLNAME_OR_TRANSPORT_PARSER.processFullName("Blue Peter");
        // then
        assertThat(fullNameValidStringFormat).isNotNull().isEqualTo("Blue Peter");
    }
}
