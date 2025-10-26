package io.giftandgo.techtest.candidate.billsullivan.service.util;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.function.BiFunction;
import java.util.regex.PatternSyntaxException;

public class StringSplitterUtil implements BiFunction<String, String, String[]> {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Override
    public String[] apply(String line, String regexPatternForDelimiter) {

        try {
            return line.split(regexPatternForDelimiter);
        } catch (PatternSyntaxException patternSyntaxException) {
            log.error("Fatal error occurred when parsing One-Line-String due to regex expression invalid. input-single-line that failed = {}, pattern-syntax-exception expression-value = {}, PatternSyntaxException-message = {}", line, regexPatternForDelimiter, patternSyntaxException.getMessage());
            throw new ValidationFailedException("Fatal error occurred when parsing One-Line-String due to regex expression invalid. input-single-line that failed = " +  line + ", pattern-syntax-exception expression-value = " + regexPatternForDelimiter + ", PatternSyntaxException-message = " + patternSyntaxException.getMessage(), patternSyntaxException);
        }
    }
}
