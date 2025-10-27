package io.giftandgo.techtest.candidate.billsullivan.service.lineprocessor;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel.IdCodeParserImpl;
import io.giftandgo.techtest.candidate.billsullivan.service.parser.userlevel.*;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.FullNameOrLikesOrTransportSelector;
import io.giftandgo.techtest.candidate.billsullivan.service.selector.TopOrAverageSpeedSelector;
import io.vavr.control.Either;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

// NOTE: slightly ran out of time.
// NOTE: bill would like to take out commonalities into a separate function,,
// NOTE: the Mockito.when() and Mockito.verify() into a function each. and just call generically
@ExtendWith(MockitoExtension.class)
public class SingleLineProcessorServiceTest {

    @Mock
    private TopAndAverageSpeedParserImpl topAndAverageSpeedParser;
    @Mock
    private FullNameAndLikesAndTransportParserImpl fullNameAndLikesAndTransportParser;
    @Mock
    private UuidParserImpl uuidParser;
    @Mock
    private IdCodeParserImpl idCodeParser;

    private SingleLineProcessorServiceInterface singleLineProcessorService;

    @BeforeEach
    public void setup() {
        singleLineProcessorService = new SingleLineProcessorServiceImpl(topAndAverageSpeedParser, fullNameAndLikesAndTransportParser, uuidParser, idCodeParser);
    }

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            "NULL"
            ""
            "     "
    """)
//    @Test
    void nullOrBlankOrEmptyInputParameterFailed(String inputParamToBeProcessed) {

        assertThat(singleLineProcessorService.processSingleLine(inputParamToBeProcessed, "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();

//        assertThat(singleLineProcessorService.processSingleLine(null, "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();
//        assertThat(singleLineProcessorService.processSingleLine("", "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();
//        assertThat(singleLineProcessorService.processSingleLine("    ", "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();
    }

    @Test
    void invalidFormattingForParsingToSingleLineFailed() {
        // given
        String invalidUuidFormat = "18148426-89e1-11ee-b9d1-0242ac1200022222222|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";
        // when+then
        assertThat(singleLineProcessorService.processSingleLine(invalidUuidFormat, "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();
    }

    @Test
    void validFormattedForParsingToSingleLineSuccess() {
        // given
        String validUuidFormat = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";
        when(uuidParser.processUuid("18148426-89e1-11ee-b9d1-0242ac120002")).thenReturn(true);
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED)).thenReturn(Either.right(12.1f));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/)).thenReturn(Either.right("John Smith"));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike" /*elementsOfSingleLine[4]*/)).thenReturn(Either.right("Rides A Bike"));
        when(idCodeParser.processIdCode("1X1D14"/*elementsOfSingleLine[1]*/)).thenReturn(true);

        // when+then
        Optional<OutputFileServiceDto> outputFileserviceDtoOptional = singleLineProcessorService.processSingleLine(validUuidFormat, "UK", "My Mr AWS boy who is not allowed on this service");
        assertThat(outputFileserviceDtoOptional).isPresent();
        OutputFileServiceDto outputFileServiceDto = outputFileserviceDtoOptional.get();
        assertThat(outputFileServiceDto.getFullName()).isEqualTo("John Smith");
        assertThat(outputFileServiceDto.getTransport()).isEqualTo("Rides A Bike");
        assertThat(outputFileServiceDto.getTopSpeed()).isEqualTo(12.1f);

        verify(uuidParser).processUuid("18148426-89e1-11ee-b9d1-0242ac120002");
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike" /*elementsOfSingleLine[4]*/);
        verify(idCodeParser).processIdCode("1X1D14"/*elementsOfSingleLine[1]*/);

    }



    @Test
    void validFormattedForParsingToSingleLineFailsDueToUuidInvalid() {
        // given
        String validUuidFormat = "18148426-89e1-11ee-b9d1-0242ac120002111|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";
        when(uuidParser.processUuid("18148426-89e1-11ee-b9d1-0242ac120002111")).thenReturn(false);
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED)).thenReturn(Either.right(12.1f));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/)).thenReturn(Either.right("John Smith"));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike" /*elementsOfSingleLine[4]*/)).thenReturn(Either.right("Rides A Bike"));
        when(idCodeParser.processIdCode("1X1D14"/*elementsOfSingleLine[1]*/)).thenReturn(true);

        // when+then
        assertThat(singleLineProcessorService.processSingleLine(validUuidFormat, "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();

        verify(uuidParser).processUuid("18148426-89e1-11ee-b9d1-0242ac120002111");
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike" /*elementsOfSingleLine[4]*/);
        verify(idCodeParser).processIdCode("1X1D14"/*elementsOfSingleLine[1]*/);

    }

    @Test
    void validFormattedForParsingToSingleLineFailsDueToLikesWrongFormat() {
        // given
        String validUuidFormat = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots Likes Likes|Rides A Bike|6.2|12.1";
        when(uuidParser.processUuid("18148426-89e1-11ee-b9d1-0242ac120002")).thenReturn(true);
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots Likes Likes"/*elementsOfSingleLine[3]*/)).thenReturn(Either.left(false));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED)).thenReturn(Either.right(12.1f));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/)).thenReturn(Either.right("John Smith"));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike" /*elementsOfSingleLine[4]*/)).thenReturn(Either.right("Rides A Bike"));
        when(idCodeParser.processIdCode("1X1D14"/*elementsOfSingleLine[1]*/)).thenReturn(true);

        // when+then
        assertThat(singleLineProcessorService.processSingleLine(validUuidFormat, "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();

        verify(uuidParser).processUuid("18148426-89e1-11ee-b9d1-0242ac120002");
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots Likes Likes"/*elementsOfSingleLine[3]*/);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike" /*elementsOfSingleLine[4]*/);
        verify(idCodeParser).processIdCode("1X1D14"/*elementsOfSingleLine[1]*/);
    }

    @Test
    void validFormattedForParsingToSingleLineFailsDueToAverageSpeedWrongFormat() {
        // given
        String validUuidFormat = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2.2|12.1";
        when(uuidParser.processUuid("18148426-89e1-11ee-b9d1-0242ac120002")).thenReturn(true);
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("6.2.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED)).thenReturn(Either.left(false));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED)).thenReturn(Either.right(12.1f));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/)).thenReturn(Either.right("John Smith"));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike" /*elementsOfSingleLine[4]*/)).thenReturn(Either.right("Rides A Bike"));
        when(idCodeParser.processIdCode("1X1D14"/*elementsOfSingleLine[1]*/)).thenReturn(true);

        // when+then
        assertThat(singleLineProcessorService.processSingleLine(validUuidFormat, "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();

        verify(uuidParser).processUuid("18148426-89e1-11ee-b9d1-0242ac120002");
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("6.2.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike" /*elementsOfSingleLine[4]*/);
        verify(idCodeParser).processIdCode("1X1D14"/*elementsOfSingleLine[1]*/);

    }

    @Test
    void validFormattedForParsingToSingleLineFailsDueTopSpeedFormatWrong() {
        // given
        String validUuidFormat = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1.2.2";
        when(uuidParser.processUuid("18148426-89e1-11ee-b9d1-0242ac120002")).thenReturn(true);
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("12.1.2.2", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED)).thenThrow(new ValidationFailedException("Something wrong with the Top Speed Format"));

        // when+then
        assertThat(singleLineProcessorService.processSingleLine(validUuidFormat, "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();

        verify(uuidParser).processUuid("18148426-89e1-11ee-b9d1-0242ac120002");
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("12.1.2.2", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED);
    }

    @Test
    void validFormattedForParsingToSingleLineFailedDueToFullNameWrongFormat() {
        // given
        String validUuidFormat = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith John John|Likes Apricots|Rides A Bike|6.2|12.1";
        when(uuidParser.processUuid("18148426-89e1-11ee-b9d1-0242ac120002")).thenReturn(true);
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED)).thenReturn(Either.right(12.1f));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith John John" /*elementsOfSingleLine[2]*/)).thenThrow(new ValidationFailedException("Full Name Wrong Format"));

        // when+then
        assertThat(singleLineProcessorService.processSingleLine(validUuidFormat, "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();

        verify(uuidParser).processUuid("18148426-89e1-11ee-b9d1-0242ac120002");
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith John John" /*elementsOfSingleLine[2]*/);

    }


    @Test
    void validFormattedForParsingToSingleLineFailedDueToTransportWrongFormat() {
        // given
        String validUuidFormat = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike Bike Bike|6.2|12.1";
        when(uuidParser.processUuid("18148426-89e1-11ee-b9d1-0242ac120002")).thenReturn(true);
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED)).thenReturn(Either.right(12.1f));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/)).thenReturn(Either.right("John Smith"));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike Bike Bike" /*elementsOfSingleLine[4]*/)).thenThrow(new ValidationFailedException("Transport wrong format"));

        // when+then
        assertThat(singleLineProcessorService.processSingleLine(validUuidFormat, "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();

        verify(uuidParser).processUuid("18148426-89e1-11ee-b9d1-0242ac120002");
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike Bike Bike" /*elementsOfSingleLine[4]*/);
    }


    @Test
    void validFormattedForParsingToSingleLineIdCodeWrongFormat() {
        // given
        String validUuidFormat = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D1444|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";
        when(uuidParser.processUuid("18148426-89e1-11ee-b9d1-0242ac120002")).thenReturn(true);
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED)).thenReturn(Either.left(true));
        when(topAndAverageSpeedParser.processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED)).thenReturn(Either.right(12.1f));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/)).thenReturn(Either.right("John Smith"));
        when(fullNameAndLikesAndTransportParser.processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike" /*elementsOfSingleLine[4]*/)).thenReturn(Either.right("Rides A Bike"));
        when(idCodeParser.processIdCode("1X1D1444"/*elementsOfSingleLine[1]*/)).thenReturn(false);

        // when+then
        assertThat(singleLineProcessorService.processSingleLine(validUuidFormat, "UK", "My Mr AWS boy who is not allowed on this service")).isEmpty();

        verify(uuidParser).processUuid("18148426-89e1-11ee-b9d1-0242ac120002");
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.LIKES, "Likes Apricots"/*elementsOfSingleLine[3]*/);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("6.2"/*elementsOfSingleLine[5]*/, TopOrAverageSpeedSelector.AVERAGE_SPEED);
        verify(topAndAverageSpeedParser).processAverageOrTopSpeed("12.1", /*elementsOfSingleLine[6]*/ TopOrAverageSpeedSelector.TOP_SPEED);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.FULL_NAME, "John Smith" /*elementsOfSingleLine[2]*/);
        verify(fullNameAndLikesAndTransportParser).processFullNameOrLikesOrTransport(FullNameOrLikesOrTransportSelector.TRANSPORT, "Rides A Bike" /*elementsOfSingleLine[4]*/);
        verify(idCodeParser).processIdCode("1X1D1444"/*elementsOfSingleLine[1]*/);
    }
}

