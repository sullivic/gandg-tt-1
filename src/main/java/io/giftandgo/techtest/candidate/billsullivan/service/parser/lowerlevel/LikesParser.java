package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.utils.validators.StringArrayValidator;
import io.vavr.control.Either;
import java.util.Optional;
import java.util.function.BiFunction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LikesParser implements LikesParserInterface {

    private final BiFunction<String, Integer, Either<Exception, Optional<String[]>>> stringArrayValidator;

    private final int requiredNumberOfElementsAfterSplitting;

    public LikesParser(
            @Value("${spring.giftandgo.ipapi.service.parser.lowerlevel.likesparser.regexpattern}") String regExPatternForDelimiter,
            @Value("${spring.giftandgo.ipapi.service.parser.lowerlevel.likesparser.elementsaftersplitting}") int requiredNumberOfElementsAfterSplitting) {
        this.stringArrayValidator = new StringArrayValidator(regExPatternForDelimiter);
        this.requiredNumberOfElementsAfterSplitting = requiredNumberOfElementsAfterSplitting;
    }

    // NOTE: Point to discuss - Is it a good pattern to have a re-usable function that throws?

    // NOTE: the examples given in this tech-test are fruits, and a single value for now,
    // NOTE: however Bill Sullivan assumes that this should be more generic in the near future,
    // NOTE: for example fruits, vegetables, ham, roast dinner,
    // NOTE: Bill also assumes that it may be made more general, i.e. a list of likes, not just one element here
    @Override
    public boolean processLikes(String weLikeFruit) throws ValidationFailedException {

        Either<Exception, Optional<String[]>> returnWeLikeFruitEither = stringArrayValidator.apply(weLikeFruit, requiredNumberOfElementsAfterSplitting);

        if (returnWeLikeFruitEither.isLeft()) {
            throw new ValidationFailedException(returnWeLikeFruitEither.getLeft());
        } else {
            Optional<String[]> weLikeFruitOptional = returnWeLikeFruitEither.get();
            return weLikeFruitOptional.isPresent();
        }
    }
}
