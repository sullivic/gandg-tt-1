package io.giftandgo.techtest.candidate.billsullivan.service.validator;

import java.util.function.BiPredicate;

import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH;

public class OneLineOuterFormatValidator implements BiPredicate<String[], Integer> {

    @Override
    public boolean test(String[] singleLineTokens, Integer splitUpTokensLength) {
        return SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH.test(singleLineTokens, splitUpTokensLength);
    }
}
