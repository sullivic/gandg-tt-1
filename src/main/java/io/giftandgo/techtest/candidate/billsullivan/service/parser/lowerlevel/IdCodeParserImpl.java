package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.utils.validators.StringMatchesRegexUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.function.Predicate;

import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.STRING_NULL_OR_BLANK;

@Component
public class IdCodeParserImpl implements IdCodeParserInterface {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final String regex;
    private final int idCodeFixedLength;
    private final Predicate<String> stringMatchesRegexUtil;

    public IdCodeParserImpl(
            @Value("${spring.giftandgo.ipapi.service.parser.lowerlevel.idcodeparser.regex}") String regex,
            @Value("${spring.giftandgo.ipapi.service.parser.lowerlevel.idcodeparser.idcodefixedlength}") int idCodeFixedLength
    ) {
        this.regex = regex;
        this.idCodeFixedLength = idCodeFixedLength;
        this.stringMatchesRegexUtil = new StringMatchesRegexUtil(regex);
    }

    @Override
    public boolean processIdCode(String idCode) {
        if (STRING_NULL_OR_BLANK.test(idCode)) return false; // failed.
        if (idCode.length() != idCodeFixedLength) return false; // failed.
        try {
            return stringMatchesRegexUtil.test(idCode);
        } catch (ValidationFailedException validationFailedException) {
            log.error("Fatal error occurred when parsing idCodeString due to regex expression invalid. input value that failed = {}, pattern-syntax-exception expression-value = {}, ValidationFailedException-message = {}", idCode, regex, validationFailedException.getMessage());
            throw validationFailedException;
        }
    }
}
