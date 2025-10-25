package io.giftandgo.techtest.candidate.billsullivan.utils.validators;

import io.vavr.control.Either;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.function.Function;

import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.STRING_NULL_OR_BLANK;

// NOTE: Bill Sullivan is choosing to use a Functional-interface.
// NOTE: also, Bill is choosing not to throw up this exception yet (directly from the lowest level).
public class FloatValidator implements Function<String, Either<Exception, Optional<Float>>> {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Override
    public Either<Exception, Optional<Float>> apply(String validateThisStringForFloat) {
        if (STRING_NULL_OR_BLANK.test(validateThisStringForFloat)) return Either.right(Optional.empty()); // failed.
        try {
            Float thisValueForDebuggingOnly = Float.parseFloat(validateThisStringForFloat);
            return Either.right(Optional.of(thisValueForDebuggingOnly));
        } catch (NumberFormatException numberFormatException) {
            log.error("Fatal error occurred when parsing stringForFloat. input value that failed = {}, NumberFormatException.message = {}", validateThisStringForFloat, numberFormatException.getMessage());
            return Either.left(numberFormatException);
        }
    }
}
