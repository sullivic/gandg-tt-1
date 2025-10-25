package io.giftandgo.techtest.candidate.billsullivan.utils.validators;

import io.vavr.control.Either;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.regex.PatternSyntaxException;

import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH;
import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.STRING_NULL_OR_BLANK;

// NOTE: Bill Sullivan is choosing to use a Functional-interface.
// NOTE: also, Bill is choosing not to throw up this exception yet (directly from the lowest level).
public class StringArrayValidator implements BiFunction<String, Integer, Either<Exception, Optional<String[]>>> {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

//    private static final String REGEX_PATTERN_NOT_GENERALISED_FOR_NOW_CONST = " ";

    private final String regexPattern;

    public StringArrayValidator(String regexPattern) {
        this.regexPattern = regexPattern;
    }

    @Override
    public Either<Exception, Optional<String[]>> apply(String validateThisStringForStringArray, Integer numberOfTokenElementsAfterSplitting) {
        if (STRING_NULL_OR_BLANK.test(validateThisStringForStringArray)) return Either.right(Optional.empty()); // failed.
        try {
            String[] stringElements = validateThisStringForStringArray.split(regexPattern);//REGEX_PATTERN_NOT_GENERALISED_FOR_NOW_CONST);
            boolean validatedContentWasOk = SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH.test(stringElements, numberOfTokenElementsAfterSplitting);
            if (!validatedContentWasOk) {
                return Either.right(Optional.empty());
            } else {
                return Either.right(Optional.of(stringElements));
            }
        } catch (PatternSyntaxException patternSyntaxException) {
            log.error("Fatal error occurred when parsing transportString due to regex expression invalid. input value that failed = {}, input number of sub-string elements expected after splitting = {}, pattern-syntax-exception expression-value = {}, PatternSyntaxException-message = {}", validateThisStringForStringArray, numberOfTokenElementsAfterSplitting, regexPattern /*REGEX_PATTERN_NOT_GENERALISED_FOR_NOW_CONST*/, patternSyntaxException.getMessage());
            return Either.left(patternSyntaxException);
        }
    }
}
