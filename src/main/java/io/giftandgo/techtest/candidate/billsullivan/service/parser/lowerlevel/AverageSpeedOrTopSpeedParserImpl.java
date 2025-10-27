package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.utils.validators.FloatValidator;
import io.vavr.control.Either;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.function.Function;

@Component
public class AverageSpeedOrTopSpeedParserImpl implements AverageSpeedOrTopSpeedParserInterface {

    private static final Function<String, Either<Exception, Optional<Float>>> FLOAT_VALIDATOR = new FloatValidator();

    // NOTE: Point to discuss - Is it a good pattern to have a re-usable function that throws?
    @Override
    public boolean processAverageSpeed(String averageSpeed) throws ValidationFailedException {
        Either<Exception, Optional<Float>> returnAverageSpeedFloatEither = FLOAT_VALIDATOR.apply(averageSpeed);

        if (returnAverageSpeedFloatEither.isLeft()) {
            throw new ValidationFailedException(returnAverageSpeedFloatEither.getLeft());
        } else {
            return returnAverageSpeedFloatEither.get().isPresent();
//            if (returnAverageSpeedFloatEither.get().isEmpty()) {
//                return false;
//            } else {
//                return true;
//            }
        }
    }

    // NOTE: Point to discuss - Is it a good pattern to have a re-usable function that throws?
    @Override
    public Float processTopSpeed(String topSpeed) throws ValidationFailedException {
        Either<Exception, Optional<Float>> returnAverageSpeedFloatEither = FLOAT_VALIDATOR.apply(topSpeed);
        if (returnAverageSpeedFloatEither.isLeft()) {
            throw new ValidationFailedException(returnAverageSpeedFloatEither.getLeft());
        } else {
            if (returnAverageSpeedFloatEither.get().isEmpty()) {
                throw new ValidationFailedException("Top Speed Parsing, returned empty content. cannot process.");
            } else {
                return returnAverageSpeedFloatEither.get().get();
            }
        }
    }
}
