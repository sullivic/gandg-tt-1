package io.giftandgo.techtest.candidate.billsullivan.service;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.giftandgo.techtest.candidate.billsullivan.service.lineprocessor.SingleLineProcessorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class MultipleLineProcessorServiceTest {

    @Mock
    private SingleLineProcessorServiceImpl singleLineProcessorService;

    private MultipleLineProcessorServiceInterface multipleLineProcessorService;

    private static final String INVALID_UUID_FORMAT = "18148426-89e1-11ee-b9d1-0242ac1200022222222|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";
    private static final String VALID_UUID_FORMAT = "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1";
    private static final String VALID_UUID_FORMAT_SECOND = "18148423-89e3-11e3-b9d3-0242ac120003|1X1D13|John David|Likes Apricots|Rides A Bike|6.3|12.3";

    @BeforeEach
    public void setup() {
        multipleLineProcessorService = new MultipleLineProcessorServiceImpl(singleLineProcessorService);
    }

    @Test
    void nullOrEmptyListInput() {
        // 1st] given+when
        Optional<List<OutputFileServiceDto>> optionalOfListOfOutputFileServiceDtoNullList = multipleLineProcessorService.handleAllLinesOfUploadedFile(null, "UK", "My Mr AWS boy who is not allowed on this service");
        // 1st] then
        assertThat(optionalOfListOfOutputFileServiceDtoNullList).isEmpty();
        // 2nd] given+when
        Optional<List<OutputFileServiceDto>> optionalOfListOfOutputFileServiceDtoEmptyList = multipleLineProcessorService.handleAllLinesOfUploadedFile(Collections.emptyList(), "UK", "My Mr AWS boy who is not allowed on this service");
        // 2nd] then
        assertThat(optionalOfListOfOutputFileServiceDtoEmptyList).isEmpty();
    }

    @Test
    void oneLineInListInput() {
        // given+when
        OutputFileServiceDto outputFileServiceDto =
                OutputFileServiceDto
                        .builder()
                        .fullName("John Smith")
                        .topSpeed(12.1f)
                        .transport("Rides A Bike")
                        .build();
        when(singleLineProcessorService.processSingleLine(VALID_UUID_FORMAT, "UK", "My Mr AWS boy who is not allowed on this service")).thenReturn(Optional.of(outputFileServiceDto));
        Optional<List<OutputFileServiceDto>> optionalOfListOfOutputFileServiceDtoOneValidLine = multipleLineProcessorService.handleAllLinesOfUploadedFile(List.of(VALID_UUID_FORMAT), "UK", "My Mr AWS boy who is not allowed on this service");
        // then
        assertThat(optionalOfListOfOutputFileServiceDtoOneValidLine).isPresent();
        assertThat(optionalOfListOfOutputFileServiceDtoOneValidLine.get()).hasSize(1);
        OutputFileServiceDto outputFileServiceDtoReturned = optionalOfListOfOutputFileServiceDtoOneValidLine.get().get(0);
        assertThat(outputFileServiceDtoReturned.getFullName()).isEqualTo("John Smith");
        assertThat(outputFileServiceDtoReturned.getTransport()).isEqualTo("Rides A Bike");
        assertThat(outputFileServiceDtoReturned.getTopSpeed()).isEqualTo(12.1f);
        verify(singleLineProcessorService).processSingleLine(VALID_UUID_FORMAT, "UK", "My Mr AWS boy who is not allowed on this service");
    }

    @Test
    void multipleLinesInListInputButOneIsInvalid() {
        // given+when
        OutputFileServiceDto outputFileServiceDto =
                OutputFileServiceDto
                        .builder()
                        .fullName("John Smith")
                        .topSpeed(12.1f)
                        .transport("Rides A Bike")
                        .build();
        OutputFileServiceDto outputFileServiceDtoSecond =
                OutputFileServiceDto
                        .builder()
                        .fullName("John David")
                        .topSpeed(12.3f)
                        .transport("Rides A Bike")
                        .build();
        when(singleLineProcessorService.processSingleLine(VALID_UUID_FORMAT, "UK", "My Mr AWS boy who is not allowed on this service")).thenReturn(Optional.of(outputFileServiceDto));
        when(singleLineProcessorService.processSingleLine(VALID_UUID_FORMAT_SECOND, "UK", "My Mr AWS boy who is not allowed on this service")).thenReturn(Optional.of(outputFileServiceDtoSecond));
        when(singleLineProcessorService.processSingleLine(INVALID_UUID_FORMAT, "UK", "My Mr AWS boy who is not allowed on this service")).thenReturn(Optional.empty());
        Optional<List<OutputFileServiceDto>> optionalOfListOfOutputFileServiceDtoMultipleLinesOneInvalid = multipleLineProcessorService.handleAllLinesOfUploadedFile(List.of(VALID_UUID_FORMAT, VALID_UUID_FORMAT_SECOND, INVALID_UUID_FORMAT), "UK", "My Mr AWS boy who is not allowed on this service");
        // then
        assertThat(optionalOfListOfOutputFileServiceDtoMultipleLinesOneInvalid).isEmpty();
        verify(singleLineProcessorService).processSingleLine(VALID_UUID_FORMAT, "UK", "My Mr AWS boy who is not allowed on this service");
        verify(singleLineProcessorService).processSingleLine(VALID_UUID_FORMAT_SECOND, "UK", "My Mr AWS boy who is not allowed on this service");
        verify(singleLineProcessorService).processSingleLine(INVALID_UUID_FORMAT, "UK", "My Mr AWS boy who is not allowed on this service");
    }

    @Test
    void multipleLinesInListInputAndAllAreValid() {
        // given+when
        OutputFileServiceDto outputFileServiceDto =
                OutputFileServiceDto
                        .builder()
                        .fullName("John Smith")
                        .topSpeed(12.1f)
                        .transport("Rides A Bike")
                        .build();
        OutputFileServiceDto outputFileServiceDtoSecond =
                OutputFileServiceDto
                        .builder()
                        .fullName("John David")
                        .topSpeed(12.3f)
                        .transport("Rides A Bike")
                        .build();
        when(singleLineProcessorService.processSingleLine(VALID_UUID_FORMAT, "UK", "My Mr AWS boy who is not allowed on this service")).thenReturn(Optional.of(outputFileServiceDto));
        when(singleLineProcessorService.processSingleLine(VALID_UUID_FORMAT_SECOND, "UK", "My Mr AWS boy who is not allowed on this service")).thenReturn(Optional.of(outputFileServiceDtoSecond));
        Optional<List<OutputFileServiceDto>> optionalOfListOfOutputFileServiceDtoMultipleLinesAllAreValid = multipleLineProcessorService.handleAllLinesOfUploadedFile(List.of(VALID_UUID_FORMAT, VALID_UUID_FORMAT_SECOND), "UK", "My Mr AWS boy who is not allowed on this service");
        // then
        assertThat(optionalOfListOfOutputFileServiceDtoMultipleLinesAllAreValid).isPresent();
        assertThat(optionalOfListOfOutputFileServiceDtoMultipleLinesAllAreValid.get()).hasSize(2);
        // TODO: assert some stuff on these properties inside the DTO inside this list.
        verify(singleLineProcessorService).processSingleLine(VALID_UUID_FORMAT, "UK", "My Mr AWS boy who is not allowed on this service");
        verify(singleLineProcessorService).processSingleLine(VALID_UUID_FORMAT_SECOND, "UK", "My Mr AWS boy who is not allowed on this service");
    }
}
