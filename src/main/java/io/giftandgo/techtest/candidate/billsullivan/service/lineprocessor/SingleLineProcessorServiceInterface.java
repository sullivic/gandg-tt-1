package io.giftandgo.techtest.candidate.billsullivan.service.lineprocessor;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import java.util.Optional;

public interface SingleLineProcessorServiceInterface {
    Optional<OutputFileServiceDto> processSingleLine(String singleLine, String requestCountryCode, String requestIspOfProvider);
}
