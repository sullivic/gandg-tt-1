package io.giftandgo.techtest.candidate.billsullivan.controller.converter;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ListOfFileServiceDtoToString implements Function<List<OutputFileServiceDto>, String> {

    private static final String END_OF_LINE_CHARACTER = "\n";

    private final Function<OutputFileServiceDto, String> outputFileServiceDtoToString = new OutputFileServiceDtoToString("|");

    @Override
    public String apply(List<OutputFileServiceDto> allLinesOfOutputFileServiceDto) {
        return
                allLinesOfOutputFileServiceDto
                        .stream()
                        .map(outputFileServiceDtoToString)
                        .collect(Collectors.joining(END_OF_LINE_CHARACTER));
    }
}
