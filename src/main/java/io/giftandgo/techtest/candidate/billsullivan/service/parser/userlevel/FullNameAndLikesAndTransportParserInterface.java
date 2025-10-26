package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.FullNameOrLikesOrTransportSelector;
import io.vavr.control.Either;

public interface FullNameAndLikesAndTransportParserInterface {

    Either<Boolean, String> processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector fullNameOrLikesOrTransportSelector, String fullNameOrLikesOrTransport) throws ValidationFailedException;
}
