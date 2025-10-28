package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;

public interface AverageSpeedOrTopSpeedParser {
    boolean processAverageSpeed(String averageSpeed) throws ValidationFailedException;
    Float processTopSpeed(String topSpeed) throws ValidationFailedException;
}
