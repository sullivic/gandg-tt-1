package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.TopOrAverageSpeedSelector;
import io.vavr.control.Either;

public interface TopAndAverageSpeedParserInterface {

    Either<Boolean, Float> processAverageOrTopSpeed(String averageOrTopSpeedString, TopOrAverageSpeedSelector topOrAverageSpeedSelector) throws ValidationFailedException;
}
