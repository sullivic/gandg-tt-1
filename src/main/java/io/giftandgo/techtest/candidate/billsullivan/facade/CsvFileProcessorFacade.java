package io.giftandgo.techtest.candidate.billsullivan.facade;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.vavr.control.Either;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.Optional;

public interface CsvFileProcessorFacade {
    Either<String/*Error message*/, Optional<List<OutputFileServiceDto>>> checkIpWhitelistedThenProcessUploadedFileContents(List<String> listOfLinesOfFileAsStrings, String requestCheckThisIpAddress);
    ResponseEntity<?> insideTryBufferedReaderBlock(List<String> allLinesOfFile, String requestUri, String requestIpAddress, long httpRequestStartedAt);
}
