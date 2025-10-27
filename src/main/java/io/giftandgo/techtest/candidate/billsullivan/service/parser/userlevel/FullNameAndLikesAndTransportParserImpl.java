package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.FullNameOrTransportParser;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.LikesParser;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.FullNameOrLikesOrTransportSelector;
import io.vavr.control.Either;
import org.springframework.stereotype.Component;

@Component
public class FullNameAndLikesAndTransportParserImpl implements FullNameAndLikesAndTransportParser {//implements BiFunction<String, FullNameOrLikesOrTransportSelector, FullNameOrLikesOrTransportContainer> {

    private final FullNameOrTransportParser fullNameOrTransportParser;
    private final LikesParser likesParser;

    public FullNameAndLikesAndTransportParserImpl(
            FullNameOrTransportParser fullNameOrTransportParser,
            LikesParser likesParser
    ) {
        this.fullNameOrTransportParser = fullNameOrTransportParser;
        this.likesParser = likesParser;
    }


    // NOTE: Point to discuss - Is it a good pattern to have a re-usable function that throws?
    @Override
    public Either<Boolean, String> processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector fullNameOrLikesOrTransportSelector, String fullNameOrLikesOrTransport) throws ValidationFailedException {

        return switch (fullNameOrLikesOrTransportSelector) {
            case FULL_NAME ->
                    Either.right(fullNameOrTransportParser.processFullName(fullNameOrLikesOrTransport));
            case LIKES ->
                    Either.left(likesParser.processLikes(fullNameOrLikesOrTransport));
            case TRANSPORT ->
                    Either.right(fullNameOrTransportParser.processTransport(fullNameOrLikesOrTransport));
        };

    }
}
