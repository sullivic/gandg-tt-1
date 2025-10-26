package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.*;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.TopOrAverageSpeedSelector;
import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.vavr.control.Either;
import org.springframework.stereotype.Component;

@Component
public class TopAndAverageSpeedParser implements TopAndAverageSpeedParserInterface {

    private final AverageSpeedOrTopSpeedParserInterface averageSpeedOrTopSpeedParserInterface;

    public TopAndAverageSpeedParser(AverageSpeedOrTopSpeedParserInterface averageSpeedOrTopSpeedParserInterface) {
        this.averageSpeedOrTopSpeedParserInterface = averageSpeedOrTopSpeedParserInterface;
    }

    @Override
    public Either<Boolean, Float> processAverageOrTopSpeed(String averageOrTopSpeedString, TopOrAverageSpeedSelector topOrAverageSpeedSelector) throws ValidationFailedException {

        return switch (topOrAverageSpeedSelector) {
            case AVERAGE_SPEED ->
                    Either.left(averageSpeedOrTopSpeedParserInterface.processAverageSpeed(averageOrTopSpeedString));
            case TOP_SPEED ->
                    Either.right(averageSpeedOrTopSpeedParserInterface.processTopSpeed(averageOrTopSpeedString));
        };
    }
}
