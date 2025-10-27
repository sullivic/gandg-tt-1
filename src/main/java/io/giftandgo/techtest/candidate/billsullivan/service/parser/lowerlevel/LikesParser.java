package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;

public interface LikesParser {
    boolean processLikes(String weLikeFruit) throws ValidationFailedException;
}
