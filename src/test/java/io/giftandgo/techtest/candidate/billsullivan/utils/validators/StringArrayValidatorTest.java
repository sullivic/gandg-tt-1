package io.giftandgo.techtest.candidate.billsullivan.utils.validators;

import io.vavr.control.Either;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import java.util.function.BiFunction;

import static org.assertj.core.api.Assertions.assertThat;

public class StringArrayValidatorTest {

    private BiFunction<String, Integer, Either<Exception, Optional<String[]>>> stringArrayValidator;

    @Test
    void nullOrEmptyInputDelimiterAsAspaceCharacter() {
        // given
        int randomLength = 123;
        stringArrayValidator = new StringArrayValidator(" ");
        // when+then
        assertThat(stringArrayValidator.apply(null, randomLength).get()).isEmpty();
        assertThat(stringArrayValidator.apply("", randomLength).get()).isEmpty();
        assertThat(stringArrayValidator.apply("    ", randomLength).get()).isEmpty();
    }

    // TODO: change to a ParameterizedTest with the length
    @Test
    void failedToParseIntoAstringArrayDelimiterAsAspaceCharacter() {
        // given
        stringArrayValidator = new StringArrayValidator(" ");
        int lengthOfStringArrayToVerify = 3;
        // when
        Either<Exception, Optional<String[]>> parsedStringArrayEither = stringArrayValidator.apply("one twoThree", lengthOfStringArrayToVerify);
        // then
        // TODO: test this one!
        assertThat(parsedStringArrayEither).isNotNull();
        assertThat(parsedStringArrayEither.isRight()).isTrue();
        Optional<String[]> stringArrayOptional = parsedStringArrayEither.get();
        assertThat(stringArrayOptional.isEmpty()).isTrue();
    }

    @Test
    void successToParseIntoAstringArrayDelimiterAsAspaceCharacter() {
        // given
        stringArrayValidator = new StringArrayValidator(" ");
        int lengthOfStringArrayToVerify = 3;
        // when
        Either<Exception, Optional<String[]>> parsedStringArrayEither = stringArrayValidator.apply("one two three", lengthOfStringArrayToVerify);
        // then
        assertThat(parsedStringArrayEither).isNotNull();
        assertThat(parsedStringArrayEither.isRight()).isTrue();
        Optional<String[]> stringArrayOptional = parsedStringArrayEither.get();
        assertThat(stringArrayOptional).isPresent();
        String[] stringArrayReturned = stringArrayOptional.get();
        assertThat(stringArrayReturned).isNotNull().hasSize(lengthOfStringArrayToVerify);
        assertThat("one").isEqualTo(stringArrayReturned[0]);
        assertThat("two").isEqualTo(stringArrayReturned[1]);
        assertThat("three").isEqualTo(stringArrayReturned[2]);
    }

    @Test
    void nullOrEmptyInputDelimiterAsApipeCharacter() {
        // given
        int randomLength = 123;
        stringArrayValidator = new StringArrayValidator("\\|");
        // when+then
        assertThat(stringArrayValidator.apply(null, randomLength).get()).isEmpty();
        assertThat(stringArrayValidator.apply("", randomLength).get()).isEmpty();
        assertThat(stringArrayValidator.apply("    ", randomLength).get()).isEmpty();
    }

    // TODO: change to a ParameterizedTest with the length
    @Test
    void failedToParseIntoAstringArrayDelimiterAsApipeCharacter() {
        // given
        stringArrayValidator = new StringArrayValidator("\\|");
        int lengthOfStringArrayToVerify = 3;
        // when
        Either<Exception, Optional<String[]>> parsedStringArrayEither = stringArrayValidator.apply("one twoThree", lengthOfStringArrayToVerify);
        // then
        assertThat(parsedStringArrayEither).isNotNull();
        assertThat(parsedStringArrayEither.isRight()).isTrue();
        Optional<String[]> stringArrayOptional = parsedStringArrayEither.get();
        assertThat(stringArrayOptional.isEmpty()).isTrue();
    }

    @Test
    void successToParseIntoAstringArrayDelimiterAsApipeCharacter() {
        // given
        stringArrayValidator = new StringArrayValidator("\\|");
        int lengthOfStringArrayToVerify = 3;
        // when
        Either<Exception, Optional<String[]>> parsedStringArrayEither = stringArrayValidator.apply("one|two|three", lengthOfStringArrayToVerify);
        // then
        assertThat(parsedStringArrayEither).isNotNull();
        assertThat(parsedStringArrayEither.isRight()).isTrue();
        Optional<String[]> stringArrayOptional = parsedStringArrayEither.get();
        assertThat(stringArrayOptional).isPresent();
        String[] stringArrayReturned = stringArrayOptional.get();
        assertThat(stringArrayReturned).isNotNull().hasSize(lengthOfStringArrayToVerify);
        assertThat("one").isEqualTo(stringArrayReturned[0]);
        assertThat("two").isEqualTo(stringArrayReturned[1]);
        assertThat("three").isEqualTo(stringArrayReturned[2]);
    }
}
