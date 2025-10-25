package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;

public interface FullNameOrTransportParserInterface {
    String processFullName(String fullName) throws ValidationFailedException;
    String processTransport(String transport) throws ValidationFailedException;
}
