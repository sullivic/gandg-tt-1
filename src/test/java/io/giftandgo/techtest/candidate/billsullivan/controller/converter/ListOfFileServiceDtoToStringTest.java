package io.giftandgo.techtest.candidate.billsullivan.controller.converter;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

public class ListOfFileServiceDtoToStringTest {
    private final ListOfFileServiceDtoToString listOfFileServiceDtoToString = new ListOfFileServiceDtoToString("\n","|");

    @Test
    void success() {
        // given
        List<OutputFileServiceDto> listDtos = List.of(POPULATE_OUTPUT_FILE_SERVICE_DTO_JOHN_DOE.get(), POPULATE_OUTPUT_FILE_SERVICE_DTO_DOROTHY_DOE.get());
        // when
        String convertedString = listOfFileServiceDtoToString.apply(listDtos);
        // then
        assertThat("John Is A Doe|Riding A Ferry|1888.9\nDorothy Doe|Riding A Enormous Ferryboat|182.9").isEqualTo(convertedString);
    }

    // NOTE: Bill does not have time to write a bunch of fail cases here.

    private static final Supplier<OutputFileServiceDto> POPULATE_OUTPUT_FILE_SERVICE_DTO_JOHN_DOE = () ->
                OutputFileServiceDto
                        .builder()
                        .requestIspOfProvider("AWWS")
                        .requestCountryCode("UA")
                        .fullName("John Is A Doe")
                        .transport("Riding A Ferry")
                        .topSpeed(1888.90f)
                        .build();

    private static final Supplier<OutputFileServiceDto> POPULATE_OUTPUT_FILE_SERVICE_DTO_DOROTHY_DOE = () ->
                OutputFileServiceDto
                        .builder()
                        .requestIspOfProvider("AWWWS")
                        .requestCountryCode("AU")
                        .fullName("Dorothy Doe")
                        .transport("Riding A Enormous Ferryboat")
                        .topSpeed(182.90f)
                        .build();
}
