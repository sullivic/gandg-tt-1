package io.giftandgo.techtest.candidate.billsullivan.service;

import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.giftandgo.techtest.candidate.billsullivan.service.lineprocessor.SingleLineProcessorServiceInterface;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

@Component
public class MultipleLineProcessorServiceImpl implements MultipleLineProcessorServiceInterface {

    private final SingleLineProcessorServiceInterface singleLineProcessorService;

    public MultipleLineProcessorServiceImpl(
            SingleLineProcessorServiceInterface singleLineProcessorService
    ) {
        this.singleLineProcessorService = singleLineProcessorService;
    }

    @Override
    public Optional<List<OutputFileServiceDto>> handleAllLinesOfUploadedFile(List<String> linesOfFileAsList, String requestCountryCode, String requestIspOfProvider) {

        // TODO: log something useful here bill.
        if (!moreThanOneValidLine.test(linesOfFileAsList)) return Optional.empty(); // no data

        // NOTE: here Bill is "filtering out" all broken+failed parsing of a single line.
        // NOTE: but what is the actual policy/business requirement here?
        // NOTE: MOST LIKELY Bill can think that we want to "fail-fast". i.e. stop processing at the first line.
        // NOTE: however, the current iteration simply processes all.
        List<Optional<OutputFileServiceDto>> listOfOptionalDto =
                linesOfFileAsList
                .stream()
                .map(singleLineOfFile -> singleLineProcessorService.processSingleLine(singleLineOfFile, requestCountryCode, requestIspOfProvider))
                .toList();

        // TODO: do we want to log something useful here bill?
        // NOTE: did any fail?
        if (!listOfOptionalDto
                .stream()
                .filter(Optional::isEmpty)
                .toList()
                .isEmpty()) return Optional.empty();

        // NOTE: collect successful data and return.
        List<OutputFileServiceDto> listOutputFileServiceDto =
                listOfOptionalDto
                    .stream()
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();

        // TODO: do we want to log something useful here bill?
        return Optional.of(listOutputFileServiceDto);

//        if (listOutputFileServiceDto.isEmpty()) {
//            return Optional.empty();
//        } else {
//            return Optional.of(listOutputFileServiceDto);
//        }
    }

    private final Predicate<List<String>> moreThanOneValidLine = linesOfFileAsList ->
        (linesOfFileAsList != null && !linesOfFileAsList.isEmpty());
}
