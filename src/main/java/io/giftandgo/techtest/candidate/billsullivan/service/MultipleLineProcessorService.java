package io.giftandgo.techtest.candidate.billsullivan.service;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import java.util.List;
import java.util.Optional;

public interface MultipleLineProcessorService {
    Optional<List<OutputFileServiceDto>> handleAllLinesOfUploadedFile(List<String> linesOfFileAsList, String requestCountryCode, String requestIspOfProvider);
}
