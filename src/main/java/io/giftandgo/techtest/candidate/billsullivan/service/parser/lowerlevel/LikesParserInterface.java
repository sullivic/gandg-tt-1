package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;

public interface LikesParserInterface {
    boolean processLikes(String weLikeFruit) throws ValidationFailedException;
}
