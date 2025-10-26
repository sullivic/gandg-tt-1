package io.giftandgo.techtest.candidate.billsullivan.facade;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.vavr.control.Either;
import java.util.List;
import java.util.Optional;

public interface CsvFileProcessorFacadeInterface {
    Either<String/*Error message*/, Optional<List<OutputFileServiceDto>>> checkIpWhitelistedThenProcessUploadedFileContents(List<String> listOfLinesOfFileAsStrings, String requestCheckThisIpAddress);
}
