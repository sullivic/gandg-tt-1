package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.utils.validators.StringArrayValidator;
import io.vavr.control.Either;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.function.BiFunction;

@Component
public class FullNameOrTransportParserImpl implements FullNameOrTransportParser {

    private final BiFunction<String, Integer, Either<Exception, Optional<String[]>>> stringArrayValidator;

    private final int requiredNumElementsForFullName;
    private final int requiredNumElementsForTransport;

    public FullNameOrTransportParserImpl(
            @Value("${spring.gift-and-go.ipapi.service.parser.lower-level.fullname-or-transport-parser.elements-after-splitting.regexpattern}") String stringArrayRegExPatternForDelimiter,
            @Value("${spring.gift-and-go.ipapi.service.parser.lower-level.fullname-or-transport-parser.elements-after-splitting.fullname}") int requiredNumElementsForFullName,
            @Value("${spring.gift-and-go.ipapi.service.parser.lower-level.fullname-or-transport-parser.elements-after-splitting.transport}") int requiredNumElementsForTransport) {
        this.stringArrayValidator = new StringArrayValidator(stringArrayRegExPatternForDelimiter);
        this.requiredNumElementsForFullName = requiredNumElementsForFullName;
        this.requiredNumElementsForTransport = requiredNumElementsForTransport;
    }

    // NOTE: Point to discuss - Is it a good pattern to have a re-usable function that throws?
    @Override
    public String processFullName(String fullName) {
        Either<Exception, Optional<String[]>> returnFullNameOrTransportEither = stringArrayValidator.apply(fullName, requiredNumElementsForFullName);

        if (returnFullNameOrTransportEither.isLeft()) {
            throw new ValidationFailedException(returnFullNameOrTransportEither.getLeft());
        } else {
            if (returnFullNameOrTransportEither.get().isEmpty()) {
                throw new ValidationFailedException("Full Name Parsing, returned empty content. cannot process.");
            } else {
                return fullName;
            }
        }
    }

    // NOTE: Point to discuss - Is it a good pattern to have a re-usable function that throws?
    @Override
    public String processTransport(String transport) {
        Either<Exception, Optional<String[]>> returnFullNameOrTransportEither = stringArrayValidator.apply(transport, requiredNumElementsForTransport);

        if (returnFullNameOrTransportEither.isLeft()) {
            throw new ValidationFailedException(returnFullNameOrTransportEither.getLeft());
        } else {
            if (returnFullNameOrTransportEither.get().isEmpty()) {
                throw new ValidationFailedException("Transport Parsing, returned empty content. cannot process.");
            } else {
                return transport;
            }
        }
    }
}