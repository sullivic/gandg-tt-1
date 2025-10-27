package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class UuidParserTest {
    private static final UuidParserInterface UUID_PARSER = new UuidParserImpl();

    @Test
    void nullOrBlankOrEmptyInputParameterFailed() {
        assertThat(UUID_PARSER.processUuid(null)).isFalse();
        assertThat(UUID_PARSER.processUuid("")).isFalse();
        assertThat(UUID_PARSER.processUuid("    ")).isFalse();
    }

    @Test
    void invalidFormattingForParsingToUuidFailed() {
        // given
        String invalidUuidFormat = "12345678-1234-1234-1234-123456789012121212";
        // when+then
        assertThatThrownBy(() -> UUID_PARSER.processUuid(invalidUuidFormat)).isInstanceOf(ValidationFailedException.class).hasMessageContaining("UUID string too large");
    }

    @Test
    void validFormattedForParsingToUuidSuccess() {
        // given
        String validUuidFormat = "12345678-1234-1234-1234-123456789012";
        // when+then
        assertThat(UUID_PARSER.processUuid(validUuidFormat)).isTrue();
    }
}
