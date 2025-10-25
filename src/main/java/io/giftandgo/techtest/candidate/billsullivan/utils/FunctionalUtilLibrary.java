package io.giftandgo.techtest.candidate.billsullivan.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.function.BiPredicate;
import java.util.function.Predicate;

// NOTE: Bill chooses an interface here, so that we can test each one of these, if we want 100% code-coverage e.g. SonarQube Enterprise!
// NOTE: therefore we remove the "private static final" modifier. OK since it is a re-usable component accessible from anywhere in this app
public interface FunctionalUtilLibrary {

    // NOTE: i want to have Functional-programming here so that it adheres to
    // NOTE: a common interface. SOLID. swap in-out different fn.
    Predicate<String> STRING_NULL_OR_BLANK = StringUtils::isBlank;

    // NOTE: we pass in the data (String array) and the length of the split-up-tokens to make this as generic as possible
    BiPredicate<String[], Integer> SPLIT_UP_BY_DELIMITER_TOKENS_LENGTH = (splitUpValues, splitUpTokensLength) ->
            (splitUpValues!=null && splitUpValues.length == splitUpTokensLength);

}
