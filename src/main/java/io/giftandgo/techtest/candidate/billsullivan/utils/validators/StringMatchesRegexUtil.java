package io.giftandgo.techtest.candidate.billsullivan.utils.validators;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.vavr.control.Either;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.PatternSyntaxException;

import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.STRING_NULL_OR_BLANK;

public class StringMatchesRegexUtil implements Predicate<String> {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    //String regex = "\\d[A-Z]\\d[A-z]\\d\\d";
    private final String regex;

    public StringMatchesRegexUtil(String regex) {
        this.regex = regex;
    }

    @Override
    public boolean test(String stringToBeMatched) throws ValidationFailedException {
        if (STRING_NULL_OR_BLANK.test(stringToBeMatched)) return false; // failed.
        try {
            boolean matched = stringToBeMatched.matches(regex);
//            System.out.println(matched);
            return matched;

        } catch (PatternSyntaxException patternSyntaxException) {
            log.error("Fatal error occurred when parsing id string due to regex expression invalid. raw-id that failed = {}, pattern-syntax-exception expression-value = {}, PatternSyntaxException-message = {}", stringToBeMatched, this.regex, patternSyntaxException.getMessage());
            throw new ValidationFailedException("Fatal error occurred when parsing id string due to regex expression invalid. raw-id that failed = " +  stringToBeMatched + ", pattern-syntax-exception expression-value = " + this.regex + ", PatternSyntaxException-message = " + patternSyntaxException.getMessage(), patternSyntaxException);
        }
    }
}
