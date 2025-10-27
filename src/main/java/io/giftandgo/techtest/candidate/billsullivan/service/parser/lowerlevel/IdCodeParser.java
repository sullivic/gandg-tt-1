package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;

public interface IdCodeParser {

    boolean processIdCode(String idCode) throws ValidationFailedException;
}
