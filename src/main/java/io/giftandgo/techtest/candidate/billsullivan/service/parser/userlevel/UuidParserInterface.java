package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;

public interface UuidParserInterface {

    boolean processUuid(String parseUuidFromString) throws ValidationFailedException;
}
