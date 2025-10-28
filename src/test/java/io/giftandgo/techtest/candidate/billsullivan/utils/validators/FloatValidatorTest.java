package io.giftandgo.techtest.candidate.billsullivan.utils.validators;

import io.vavr.control.Either;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

public class FloatValidatorTest {

    private static final Function<String, Either<Exception, Optional<Float>>> FLOAT_VALIDATOR = new FloatValidator();

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            "NULL"
            ""
            "     "
    """)
    void nullOrEmptyInput(String inputParamToBeParsed) {
        assertThat(FLOAT_VALIDATOR.apply(inputParamToBeParsed).get()).isEmpty();
    }

    @Test
    void failedToParseIntoAfloat() {
        // given
        String invalidFloatString = "331._4455";
        // when
        Either<Exception, Optional<Float>> parsedFloatEither = FLOAT_VALIDATOR.apply(invalidFloatString);
        // then
        assertThat(parsedFloatEither).isNotNull();
        assertThat(parsedFloatEither.isLeft()).isTrue();
        Exception exc = parsedFloatEither.getLeft();
        assertThat(exc).isInstanceOf(IllegalArgumentException.class).hasMessage("For input string: \"331._4455\"");
    }

    @Test
    void successToParseIntoAfloat() {
        // given
        String validFloatString = "331.4455";
        // when
        Either<Exception, Optional<Float>> parsedFloatEither = FLOAT_VALIDATOR.apply(validFloatString);
        // then
        assertThat(parsedFloatEither).isNotNull();
        assertThat(parsedFloatEither.isRight()).isTrue();
        Optional<Float> floatOptional = parsedFloatEither.get();
        assertThat(floatOptional).isPresent();
        assertThat(Float.parseFloat(validFloatString)).isEqualTo(floatOptional.get());
    }
}
