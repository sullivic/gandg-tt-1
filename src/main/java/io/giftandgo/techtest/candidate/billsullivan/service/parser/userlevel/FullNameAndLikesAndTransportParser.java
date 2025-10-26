package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.FullNameOrTransportParserInterface;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.LikesParserInterface;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.FullNameOrLikesOrTransportSelector;
import io.vavr.control.Either;
import org.springframework.stereotype.Component;

@Component
public class FullNameAndLikesAndTransportParser implements FullNameAndLikesAndTransportParserInterface {//implements BiFunction<String, FullNameOrLikesOrTransportSelector, FullNameOrLikesOrTransportContainer> {

    private final FullNameOrTransportParserInterface fullNameOrTransportParserInterface;
    private final LikesParserInterface likesParserInterface;

    public FullNameAndLikesAndTransportParser(
            FullNameOrTransportParserInterface fullNameOrTransportParserInterface,
            LikesParserInterface likesParserInterface
    ) {
        this.fullNameOrTransportParserInterface = fullNameOrTransportParserInterface;
        this.likesParserInterface = likesParserInterface;
    }


    // NOTE: Point to discuss - Is it a good pattern to have a re-usable function that throws?
    @Override
    public Either<Boolean, String> processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector fullNameOrLikesOrTransportSelector, String fullNameOrLikesOrTransport) throws ValidationFailedException {

        return switch (fullNameOrLikesOrTransportSelector) {
            case FULL_NAME ->
                    Either.right(fullNameOrTransportParserInterface.processFullName(fullNameOrLikesOrTransport));
            case LIKES ->
                    Either.left(likesParserInterface.processLikes(fullNameOrLikesOrTransport));
            case TRANSPORT ->
                    Either.right(fullNameOrTransportParserInterface.processTransport(fullNameOrLikesOrTransport));
        };

    }
}
