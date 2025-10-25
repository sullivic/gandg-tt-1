package io.giftandgo.techtest.candidate.billsullivan.controller.converter;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import java.util.function.Function;

// NOTE: most likely this does not need to be its own component.
// NOTE: showcasing this, in case we want flexibility to swap-in-and-out another implementation.
// NOTE: also - if our company wants to achieve 100% code coverage & bug-free code in e.g. SonarQube Enterprise.
public class OutputFileServiceDtoToString implements Function<OutputFileServiceDto, String> {

    private final String delimiter;

    public OutputFileServiceDtoToString(String delimiter) {
        this.delimiter = delimiter;
    }

    @Override
    public String apply(OutputFileServiceDto outputFileServiceDto) {
        return outputFileServiceDto.getFullName() + delimiter + outputFileServiceDto.getTransport() + delimiter + outputFileServiceDto.getTopSpeed();
    }
}
