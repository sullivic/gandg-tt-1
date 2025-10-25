package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.utils.validators.StringArrayValidator;
import io.vavr.control.Either;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.function.BiFunction;

@Component
public class FullNameOrTransportParser implements FullNameOrTransportParserInterface {

    private final BiFunction<String, Integer, Either<Exception, Optional<String[]>>> stringArrayValidator;

    private final int requiredNumberOfElementsAfterSplittingForFullName;
    private final int requiredNumberOfElementsAfterSplittingForTransport;

    public FullNameOrTransportParser(
            @Value("${spring.giftandgo.ipapi.service.parser.lowerlevel.fullnameortransportparser.elementsaftersplitting.regexpattern}") String stringArrayRegExPatternForDelimiter,
            @Value("${spring.giftandgo.ipapi.service.parser.lowerlevel.fullnameortransportparser.elementsaftersplitting.fullname}") int requiredNumberOfElementsAfterSplittingForFullName,
            @Value("${spring.giftandgo.ipapi.service.parser.lowerlevel.fullnameortransportparser.elementsaftersplitting.transport}") int requiredNumberOfElementsAfterSplittingForTransport) {
        this.stringArrayValidator = new StringArrayValidator(stringArrayRegExPatternForDelimiter);
        this.requiredNumberOfElementsAfterSplittingForFullName = requiredNumberOfElementsAfterSplittingForFullName;
        this.requiredNumberOfElementsAfterSplittingForTransport = requiredNumberOfElementsAfterSplittingForTransport;
    }

    // NOTE: Point to discuss - Is it a good pattern to have a re-usable function that throws?
    @Override
    public String processFullName(String fullName) {
        Either<Exception, Optional<String[]>> returnFullNameOrTransportEither = stringArrayValidator.apply(fullName, requiredNumberOfElementsAfterSplittingForFullName);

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
        Either<Exception, Optional<String[]>> returnFullNameOrTransportEither = stringArrayValidator.apply(transport, requiredNumberOfElementsAfterSplittingForTransport);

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