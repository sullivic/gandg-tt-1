package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

public class FullNameOrTransportParserTest {
    private static final FullNameOrTransportParserInterface FULLNAME_OR_TRANSPORT_PARSER = new FullNameOrTransportParser(" ", 2, 3);

    @Test
    void nullOrEmptyStringFailedForTransport() {
        // 1st] given+when
        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processTransport("")).isInstanceOf(ValidationFailedException.class).hasMessage("Transport Parsing, returned empty content. cannot process.");
        // 2nd] given+when
        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processTransport(null)).isInstanceOf(ValidationFailedException.class).hasMessage("Transport Parsing, returned empty content. cannot process.");
        // 3rd] given+when
        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processTransport("    ")).isInstanceOf(ValidationFailedException.class).hasMessage("Transport Parsing, returned empty content. cannot process.");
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


    @Test
    void nullOrEmptyStringFailedForFullName() {
        // 1st] given+when
        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processFullName("")).isInstanceOf(ValidationFailedException.class).hasMessage("Full Name Parsing, returned empty content. cannot process.");
        // 2nd] given+when
        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processFullName(null)).isInstanceOf(ValidationFailedException.class).hasMessage("Full Name Parsing, returned empty content. cannot process.");
        // 3rd] given+when
        assertThatThrownBy(() -> FULLNAME_OR_TRANSPORT_PARSER.processFullName("    ")).isInstanceOf(ValidationFailedException.class).hasMessage("Full Name Parsing, returned empty content. cannot process.");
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
