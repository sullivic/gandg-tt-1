package io.giftandgo.techtest.candidate.billsullivan.utils.validators;

import io.vavr.control.Either;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.STRING_NULL_OR_BLANK;

// NOTE: Bill Sullivan is choosing to use a Functional-interface.
// NOTE: also, Bill is choosing not to throw up this exception yet (directly from the lowest level).
public class UuidValidator implements Function<String, Either<Exception, Optional<UUID>>> {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Override
    public Either<Exception, Optional<UUID>> apply(String validateThisStringForUuid) {
        if (STRING_NULL_OR_BLANK.test(validateThisStringForUuid)) return Either.right(Optional.empty()); // failed.
        try {
            UUID thisValueForDebuggingOnly = UUID.fromString(validateThisStringForUuid);
            return Either.right(Optional.of(thisValueForDebuggingOnly));
        } catch (IllegalArgumentException illegalArgumentException) {
            log.error("Fatal error occurred when parsing string value to UUID. input value that failed = {}, illegalArgumentException.message = {}", validateThisStringForUuid, illegalArgumentException.getMessage());
            return Either.left(illegalArgumentException);
        }
    }
}
