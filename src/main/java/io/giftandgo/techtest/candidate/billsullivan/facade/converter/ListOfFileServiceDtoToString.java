package io.giftandgo.techtest.candidate.billsullivan.facade.converter;

import io.giftandgo.techtest.candidate.billsullivan.controller.converter.OutputFileServiceDtoToString;
import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ListOfFileServiceDtoToString implements Function<List<OutputFileServiceDto>, String> {

    private final String endOfLineCharacter;

    private final Function<OutputFileServiceDto, String> outputFileServiceDtoToString;

    public ListOfFileServiceDtoToString(
            String endOfLineCharacter,
            String outputFileDelimiterCharacter) {
        this.endOfLineCharacter = endOfLineCharacter;
        this.outputFileServiceDtoToString = new OutputFileServiceDtoToString(outputFileDelimiterCharacter);
    }

    @Override
    public String apply(List<OutputFileServiceDto> allLinesOfOutputFileServiceDto) {
        return
                allLinesOfOutputFileServiceDto
                        .stream()
                        .map(outputFileServiceDtoToString)
                        .collect(Collectors.joining(endOfLineCharacter));
    }
}
