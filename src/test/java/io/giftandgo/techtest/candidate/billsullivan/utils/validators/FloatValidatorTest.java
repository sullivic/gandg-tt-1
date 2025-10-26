package io.giftandgo.techtest.candidate.billsullivan.utils.validators;

import io.vavr.control.Either;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

public class FloatValidatorTest {

    private static final Function<String, Either<Exception, Optional<Float>>> FLOAT_VALIDATOR = new FloatValidator();

    @Test
    void nullOrEmptyInput() {
        assertThat(FLOAT_VALIDATOR.apply(null).get()).isEmpty();
        assertThat(FLOAT_VALIDATOR.apply("").get()).isEmpty();
        assertThat(FLOAT_VALIDATOR.apply("    ").get()).isEmpty();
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
