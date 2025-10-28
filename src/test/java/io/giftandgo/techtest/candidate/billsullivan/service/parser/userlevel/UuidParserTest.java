package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class UuidParserTest {
    private static final UuidParser UUID_PARSER = new UuidParserImpl();

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            "NULL"
            ""
            "     "
    """)
    void nullOrBlankOrEmptyInputParameterFailed(String inputParamToBeProcessed) {
        assertThat(UUID_PARSER.processUuid(inputParamToBeProcessed)).isFalse();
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
