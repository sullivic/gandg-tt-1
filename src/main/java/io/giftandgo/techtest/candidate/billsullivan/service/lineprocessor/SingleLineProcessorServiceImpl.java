package io.giftandgo.techtest.candidate.billsullivan.service.lineprocessor;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.IdCodeParserInterface;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel.*;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.FullNameOrLikesOrTransportSelector;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.TopOrAverageSpeedSelector;
import io.giftandgo.techtest.candidate.billsullivan.service.util.StringSplitterUtil;
import io.giftandgo.techtest.candidate.billsullivan.service.validator.OneLineOuterFormatValidator;
import io.vavr.control.Either;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.function.*;

import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.STRING_NULL_OR_BLANK;

@Component
public class SingleLineProcessorServiceImpl implements SingleLineProcessorServiceInterface {

    private final BiPredicate<String[], Integer> oneLineOuterFormatValidator = new OneLineOuterFormatValidator();

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final TopAndAverageSpeedParserInterface topAndAverageSpeedParser;
    private final FullNameAndLikesAndTransportParserInterface fullNameAndLikesAndTransportParser;
    private final UuidParserInterface uuidParser;
    private final IdCodeParserInterface idCodeParser;

    private final BiFunction<String, String, String[]> stringSplitterUtil = new StringSplitterUtil();

    public SingleLineProcessorServiceImpl(TopAndAverageSpeedParserInterface topAndAverageSpeedParser,
                                          FullNameAndLikesAndTransportParserInterface fullNameAndLikesAndTransportParser,
                                          UuidParserInterface uuidParser,
                                          IdCodeParserInterface idCodeParser) {
        this.uuidParser = uuidParser;
        this.idCodeParser = idCodeParser;
        this.topAndAverageSpeedParser = topAndAverageSpeedParser;
        this.fullNameAndLikesAndTransportParser = fullNameAndLikesAndTransportParser;
    }

    @Override
    public Optional<OutputFileServiceDto> processSingleLine(String singleLine, String requestCountryCode, String requestIspOfProvider) {

        // TODO: maybe we want to log something useful here if this check fails.
        if (STRING_NULL_OR_BLANK.test(singleLine)) return Optional.empty();

        try {
            String[] elementsOfSingleLine = stringSplitterUtil.apply(singleLine,"\\|");

            // TODO: maybe we want to log something useful here if this check fails.
            if (!oneLineOuterFormatValidator.test(elementsOfSingleLine, 7)) return Optional.empty();

            boolean uuidOk = uuidParser.processUuid(elementsOfSingleLine[0]);
            // TODO: CODE. need parser etc.
            Either<Boolean, String> likesOkEither = fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, elementsOfSingleLine[3]);
            Either<Boolean, Float> averageSpeedOkEither = topAndAverageSpeedParser.processAverageOrTopSpeed(elementsOfSingleLine[5], TopOrAverageSpeedSelector.AVERAGE_SPEED);

            Either<Boolean, Float> topSpeedEither = topAndAverageSpeedParser.processAverageOrTopSpeed(elementsOfSingleLine[6], TopOrAverageSpeedSelector.TOP_SPEED);

            Either<Boolean, String> fullNameEither = fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, elementsOfSingleLine[2]);
            Either<Boolean, String> transportEither = fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, elementsOfSingleLine[4]);

            boolean idOk = idCodeParser.processIdCode(elementsOfSingleLine[1]);

            // TODO: maybe we want to log something useful here if this check fails.
            if (
                    !uuidOk
                    ||
                    !idOk
                    || (likesOkEither==null || !likesOkEither.isLeft() || !likesOkEither.getLeft())
                    || (averageSpeedOkEither==null || !averageSpeedOkEither.isLeft() || !averageSpeedOkEither.getLeft())
                    || (fullNameEither==null || !fullNameEither.isRight() || StringUtils.isBlank(fullNameEither.get()))
                    || (transportEither==null || !transportEither.isRight() || StringUtils.isBlank(transportEither.get()))
                    || (topSpeedEither==null || !topSpeedEither.isRight())
            ) {
                // failed.
                return Optional.empty();
            }


        return Optional.of(
                OutputFileServiceDto
                        .builder()
                        .fullName(fullNameEither.get())
                        .transport(transportEither.get())
                        .topSpeed(topSpeedEither.get())
                        .requestCountryCode(requestCountryCode)
                        .requestIspOfProvider(requestIspOfProvider)
                        .build());

        } catch (Exception exception) {
            log.error("Single Line Processor Service failed for input-raw-string {}, with validation-failed-exception with message {}", singleLine, exception.getMessage());
            // NOTE: Bill is now choosing never to throw from here.
            // NOTE: this is so that the level above, can forget about issues,
            // NOTE: and within the StreamApi simply filter out errors.
            // NOTE: obviously i would hope to have some actual business-requirements and ACs to work from
            // throw validationFailedException;
            return Optional.empty();
        }
    }
}
