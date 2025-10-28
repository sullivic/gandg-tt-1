package io.giftandgo.techtest.candidate.billsullivan.utils.validators;

import io.vavr.control.Either;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

public class UuidValidatorTest {

    private static final Function<String, Either<Exception, Optional<UUID>>> UUID_VALIDATOR = new UuidValidator();

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            "NULL"
            ""
            "     "
    """)
    void nullOrEmptyInput(String inputParamToBeParsed) {
        assertThat(UUID_VALIDATOR.apply(inputParamToBeParsed).get()).isEmpty();
    }

    @Test
    void failedToParseIntoAuuid() {
        // given
        String invalidUuidString = "12345678-1234-1234-1234-12345678901212121212";
        // whenn
        Either<Exception, Optional<UUID>> parsedUuidEither = UUID_VALIDATOR.apply(invalidUuidString);
        // then
        assertThat(parsedUuidEither).isNotNull();
        assertThat(parsedUuidEither.isLeft()).isTrue();
        Exception exc = parsedUuidEither.getLeft();
        assertThat(exc).isInstanceOf(IllegalArgumentException.class).hasMessage("UUID string too large");
    }

    @Test
    void successToParseIntoAuuid() {
        // given
        String validUuidString = "12345678-1234-1234-1234-123456789012";
        // when
        Either<Exception, Optional<UUID>> parsedUuidEither = UUID_VALIDATOR.apply(validUuidString);
        // then
        assertThat(parsedUuidEither).isNotNull();
        assertThat(parsedUuidEither.isRight()).isTrue();
        Optional<UUID> uuidOptional = parsedUuidEither.get();
        assertThat(uuidOptional).isPresent();
        assertThat(validUuidString).isEqualTo(uuidOptional.get().toString());
    }
}
