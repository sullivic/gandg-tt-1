package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.*;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.TopOrAverageSpeedSelector;
import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.vavr.control.Either;
import org.springframework.stereotype.Component;

@Component
public class TopAndAverageSpeedParserImpl implements TopAndAverageSpeedParserInterface {

    private final AverageSpeedOrTopSpeedParserInterface averageSpeedOrTopSpeedParser;

    public TopAndAverageSpeedParserImpl(AverageSpeedOrTopSpeedParserInterface averageSpeedOrTopSpeedParser) {
        this.averageSpeedOrTopSpeedParser = averageSpeedOrTopSpeedParser;
    }

    @Override
    public Either<Boolean, Float> processAverageOrTopSpeed(String averageOrTopSpeedString, TopOrAverageSpeedSelector topOrAverageSpeedSelector) throws ValidationFailedException {

        return switch (topOrAverageSpeedSelector) {
            case AVERAGE_SPEED ->
                    Either.left(averageSpeedOrTopSpeedParser.processAverageSpeed(averageOrTopSpeedString));
            case TOP_SPEED ->
                    Either.right(averageSpeedOrTopSpeedParser.processTopSpeed(averageOrTopSpeedString));
        };
    }
}
