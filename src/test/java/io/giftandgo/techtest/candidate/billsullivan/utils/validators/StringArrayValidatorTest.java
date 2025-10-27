package io.giftandgo.techtest.candidate.billsullivan.utils.validators;

import io.vavr.control.Either;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.Optional;
import java.util.function.BiFunction;

import static org.assertj.core.api.Assertions.assertThat;

public class StringArrayValidatorTest {

    private BiFunction<String, Integer, Either<Exception, Optional<String[]>>> stringArrayValidator;

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            "NULL"
            ""
            "     "
    """)
    void nullOrEmptyInputWithSpaceDelimiter(String nullOrEmptyStringInputParam) {
        // given
        int randomLength = 123;
        stringArrayValidator = new StringArrayValidator(" ");
        // when+then
        assertThat(stringArrayValidator.apply(nullOrEmptyStringInputParam, randomLength).get()).isEmpty();
    }

    @Test
    void failedToParseWithSpaceDelimiter() {
        // given
        stringArrayValidator = new StringArrayValidator(" ");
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
    void successToParseWithSpaceDelimiter() {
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


    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            "NULL"
            ""
            "     "
    """)
    void nullOrEmptyInputWithPipeDelimiter(String nullOrEmptyInputParam) {
        // given
        int randomLength = 123;
        stringArrayValidator = new StringArrayValidator("\\|");
        // when+then
        assertThat(stringArrayValidator.apply(nullOrEmptyInputParam, randomLength).get()).isEmpty();
    }

    @Test
    void failedToParseWithPipeDelimiter() {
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
    void successToParseWithPipeDelimiter() {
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
