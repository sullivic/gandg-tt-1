package io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel;

import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.utils.validators.UuidValidator;
import io.vavr.control.Either;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Component
public class UuidParserImpl implements UuidParserInterface {

    private static final Function<String, Either<Exception, Optional<UUID>>> UUID_VALIDATOR = new UuidValidator();

    // NOTE: Point to discuss - Is it a good pattern to have a re-usable function that throws?
    @Override
    public boolean processUuid(String parseUuidFromString) throws ValidationFailedException {

        Either<Exception, Optional<UUID>> returnedUuidEither = UUID_VALIDATOR.apply(parseUuidFromString);

        if (returnedUuidEither.isLeft()) {
            throw new ValidationFailedException(returnedUuidEither.getLeft());
        } else {
            Optional<UUID> uuidOptional = returnedUuidEither.get();
            return uuidOptional.isPresent();
        }
    }
}
