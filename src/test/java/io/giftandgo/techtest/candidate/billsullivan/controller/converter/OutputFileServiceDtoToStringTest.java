package io.giftandgo.techtest.candidate.billsullivan.controller.converter;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class OutputFileServiceDtoToStringTest {
    private static final OutputFileServiceDtoToString outputFileServiceDtoToString = new OutputFileServiceDtoToString("|");

    @Test
    void success() {
        // given
        OutputFileServiceDto outputFileServiceDto =
                OutputFileServiceDto
                        .builder()
                        .requestIspOfProvider("AWWS")
                        .requestCountryCode("UA")
                        .fullName("John Is A Doe")
                        .transport("Riding A Ferry")
                        .topSpeed(1888.90f)
                        .build();
        // when
        String convertedToString = outputFileServiceDtoToString.apply(outputFileServiceDto);
        // then
        assertThat("John Is A Doe|Riding A Ferry|1888.9").isEqualTo(convertedToString);
    }

    // NOTE: Bill doesnt have time to add a bunch of fail cases here.

}
