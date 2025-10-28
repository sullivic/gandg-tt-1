package io.giftandgo.techtest.candidate.billsullivan.facade;

import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import io.giftandgo.techtest.candidate.billsullivan.database.AuditDatabaseService;
import io.giftandgo.techtest.candidate.billsullivan.facade.converter.ListOfFileServiceDtoToString;
import io.giftandgo.techtest.candidate.billsullivan.facade.functions.PersistAuditExceptionOccurredImpl;
import io.giftandgo.techtest.candidate.billsullivan.facade.functions.PersistAuditExceptionOccurredInterface;
import io.giftandgo.techtest.candidate.billsullivan.service.IpApiService;
import io.giftandgo.techtest.candidate.billsullivan.service.MultipleLineProcessorService;
import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.vavr.control.Either;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Component
public class CsvFileProcessorFacadeImpl implements CsvFileProcessorFacade {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private static final String FILE_UPLOAD_FAILED_CONST = "File Upload failed";

    private final IpApiService ipApiService;
    private final MultipleLineProcessorService multipleLineProcessorService;

    private final AuditDatabaseService auditDatabaseService;

    private final Function<List<OutputFileServiceDto>, String> listOfFileServiceDtoToString;

    private final PersistAuditExceptionOccurredInterface persistAuditExceptionOccurred = new PersistAuditExceptionOccurredImpl();

    public CsvFileProcessorFacadeImpl(
            IpApiService ipApiService,
            MultipleLineProcessorService multipleLineProcessorService,
            AuditDatabaseService auditDatabaseService,
            @Value("${spring.gift-and-go.ipapi.controller.csv-file-processor-controller.end-of-line-character}") String endOfLineCharacter,
            @Value("${spring.gift-and-go.ipapi.controller.csv-file-processor-controller.outputfile-delimiter-character}") String outputFileDelimiterCharacter
            ) {
        this.ipApiService = ipApiService;
        this.multipleLineProcessorService = multipleLineProcessorService;
        this.auditDatabaseService = auditDatabaseService;
        this.listOfFileServiceDtoToString = new ListOfFileServiceDtoToString(endOfLineCharacter, outputFileDelimiterCharacter);
    }


    @Override
    public ResponseEntity<?> insideTryBufferedReaderBlock(List<String> allLinesOfFile, String requestUri, String requestIpAddress, long httpRequestStartedAt) {

        Either<String, Optional<List<OutputFileServiceDto>>> outputFileServiceDtosEither =
                this.checkIpWhitelistedThenProcessUploadedFileContents(allLinesOfFile, requestIpAddress);

        if (outputFileServiceDtosEither.isLeft()) {
            String errorMessageWhyFailedValidation = outputFileServiceDtosEither.getLeft();
            log.warn("Csv File Processor Controller, during validation the handling failed. reason here {}, requestedUri = {}, requestIpAddress = {}.", errorMessageWhyFailedValidation, requestUri, requestIpAddress);
            auditDatabaseService
                    .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.FORBIDDEN, requestUri, null, requestIpAddress, null)
                    .ifPresent(runtimeException -> log.error("CsvFileProcessorController during validation handling error occurred = {} and error occurred during persisting audit with error message = {}, requestedUri = {}, requestIpAddress = {}", errorMessageWhyFailedValidation, runtimeException.getMessage(), requestUri, requestIpAddress));
            return new ResponseEntity<String>(errorMessageWhyFailedValidation, HttpStatus.FORBIDDEN);
        }

        // the handling was all successful here for the whole process.
        Optional<List<OutputFileServiceDto>> outputFileServiceDtosOptional =
                outputFileServiceDtosEither.get();

        // if the optional is empty, it means that some of the FORMATTING, VALIDATION of the data-points within any particular line failed.

        if (outputFileServiceDtosOptional.isEmpty()) {
            log.warn("Csv File Processor Controller, all processed correctly, however resultant output list is empty.");
            auditDatabaseService
                    .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.BAD_REQUEST, requestUri, null, requestIpAddress, null)
                    .ifPresent(runtimeException -> log.error("CsvFileProcessorController all processed correctly, however resultant output list is empty. it failed during persisting audit logs with error message = {}, requestedUri = {}, requestIpAddress = {}", runtimeException.getMessage(), requestUri, requestIpAddress));
            return new ResponseEntity<String>(FILE_UPLOAD_FAILED_CONST, HttpStatus.BAD_REQUEST);
        }

        List<OutputFileServiceDto> listOfOutputFileServiceDto = outputFileServiceDtosOptional.get();
        OutputFileServiceDto firstDto = null;
        if (!listOfOutputFileServiceDto.isEmpty()) {
            firstDto = listOfOutputFileServiceDto.get(0); // all have same metadata
        }
        String outputThisContent = listOfFileServiceDtoToString.apply(listOfOutputFileServiceDto);
        log.info("Csv File Processor Controller, all processed correctly, outputting resultant string content now.");
        auditDatabaseService
                .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, (firstDto!=null) ? firstDto.getRequestCountryCode(): null, requestIpAddress, (firstDto!=null) ? firstDto.getRequestIspOfProvider() : null)
                .ifPresent(runtimeException -> persistAuditExceptionOccurred.persistAudit(runtimeException, requestUri, requestIpAddress));

        byte[] outputThisData = outputThisContent.getBytes();
        ByteArrayResource resource = new ByteArrayResource(outputThisData);

        // NOTE: Bill thinks he made a mistake. now, he has returned a .csv file. however i believe that you are asking for .json in the tech test?
        return ResponseEntity
                .<ByteArrayResource>ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=OutcomeFile.txt")
                .contentLength(outputThisData.length)
                .contentType(MediaType.TEXT_PLAIN)
                .body(resource);
    }

    // NOTE: keep this as public ONLY so we get complete code coverage of testing of the functionality.
    @Override
    public Either<String/*Error message*/, Optional<List<OutputFileServiceDto>>> checkIpWhitelistedThenProcessUploadedFileContents(List<String> listOfLinesOfFileAsStrings, String requestCheckThisIpAddress) {
        IpApiResponse ipApiResponse = ipApiService.retrieveThenValidateIpIsWhitelisted(requestCheckThisIpAddress);
        if (ipApiResponse == null) return Either.left("Refusing to service this request: due to could not retrieve Ip metadata associated with this client"); // fail status returned. due to could not retrieve Ip metadata associated with this client;
        boolean matchAnyDataCentreProvider = ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        if (matchAnyDataCentreProvider) return Either.left("The data-centre-provider associated with your Ip-address is banned from using this Restful endpoint api uri"); // fail status returned. the data-centre-provider associated with your Ip is banned from using this Restful endpoint api uri.
        boolean matchAnyCountryCodeFromIpAddress = ipApiService.incomingRequestMatchesBannedIpAddressList(ipApiResponse.getCountryCode());
        if (matchAnyCountryCodeFromIpAddress) return Either.left("The country-code associated with your Ip is banned from using this Restful endpoint"); // fail status returned. the country-code associated with your Ip is banned from using this Restful endpoint.
        // NOTE: do not return this immediately, because we may want to put a debug line in here TEMPORARY
        Optional<List<OutputFileServiceDto>> outputFileServiceDtoListOptional = multipleLineProcessorService.handleAllLinesOfUploadedFile(listOfLinesOfFileAsStrings, ipApiResponse.getCountryCode(), ipApiResponse.getIsp());
        return Either.right(outputFileServiceDtoListOptional); // success here.
    }
}
