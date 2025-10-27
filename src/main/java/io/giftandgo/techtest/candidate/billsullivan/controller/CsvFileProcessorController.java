package io.giftandgo.techtest.candidate.billsullivan.controller;

import io.giftandgo.techtest.candidate.billsullivan.controller.converter.ListOfFileServiceDtoToString;
import io.giftandgo.techtest.candidate.billsullivan.controller.dto.RequestParams;
import io.giftandgo.techtest.candidate.billsullivan.database.AuditDatabaseServiceInterface;
import io.giftandgo.techtest.candidate.billsullivan.facade.CsvFileProcessorFacadeImpl;
import io.giftandgo.techtest.candidate.billsullivan.facade.CsvFileProcessorFacadeInterface;
import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.giftandgo.techtest.candidate.billsullivan.service.exception.ValidationFailedException;
import io.vavr.control.Either;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

@Controller
public class CsvFileProcessorController {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final CsvFileProcessorFacadeInterface csvFileProcessorFacade;
    private final AuditDatabaseServiceInterface auditDatabaseService;
    private final Function<List<OutputFileServiceDto>, String> listOfFileServiceDtoToString = new ListOfFileServiceDtoToString();

    public CsvFileProcessorController(
            CsvFileProcessorFacadeInterface csvFileProcessorFacade,
            AuditDatabaseServiceInterface auditDatabaseService
    ) {
        this.csvFileProcessorFacade = csvFileProcessorFacade;
        this.auditDatabaseService = auditDatabaseService;
    }


//    class RequestParamDto {};
//    private ResponseEntity<?> xyz(long httpRequestStartedAt, String requestUri, String requestIpAddress) {

    private final BiFunction<RequestParams, AuditDatabaseServiceInterface, ResponseEntity<?>> allLinesOfFileAreEmpty = (requestParams, auditDatabaseService) -> {

        long httpRequestStartedAt = requestParams.getHttpRequestStartedAt();
        String requestUri = requestParams.getRequestUri();
        String requestIpAddress = requestParams.getRequestIpAddress();

        log.warn("Csv File Processor Controller, during reading the contents of the uploaded file failed. requestUri = {}, requestedIpAddress = {}.", requestUri, requestIpAddress);
        auditDatabaseService
                .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.FORBIDDEN, requestUri, null, requestIpAddress, null)
                .ifPresent(runtimeException -> log.error("CsvFileProcessorController, during reading the contents of the uploaded file failed. requestUri = {}, requestedIpAddress = {}.", runtimeException.getMessage(), requestUri, requestIpAddress));
        ResponseEntity<?> responseEntityGeneric = new ResponseEntity<String>("CsvFileProcessorController, during reading the contents of the uploaded file failed. requestUri = "+requestUri+", requestedIpAddress = "+requestIpAddress+".", HttpStatus.FORBIDDEN);
        return responseEntityGeneric;
    };

    @RequestMapping(name = "/api/file-content", value = "/api/file-content", method = RequestMethod.POST, consumes = "multipart/form-data", produces = "text/plain")
    public ResponseEntity<?> processingTheFileEndpoint(HttpServletRequest request, HttpServletResponse response) {

        String requestUri = request.getRequestURI();
        String requestIpAddress = request.getRemoteAddr();
        long httpRequestStartedAt = System.currentTimeMillis();

        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        MultipartFile multipartFileBeingUploaded = multipartRequest.getFile("file-being-uploaded");

        if (multipartFileBeingUploaded==null) {
            log.error("CsvFileProcessorController methodName=processingTheFileEndpoint(), requestedUri = {}, requestIpAddress = {}, File upload(incoming data) failed. lets log this.", requestUri, requestIpAddress);
            auditDatabaseService
                    .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.BAD_REQUEST, requestUri, null, requestIpAddress, null)
                    .ifPresent(runtimeException -> log.error("CsvFileProcessorController could not successfully save the Audit record exception with message = {}, requestedUri = {}, requestIpAddress = {}", runtimeException.getMessage(), requestUri, requestIpAddress));
            return new ResponseEntity<String>("File Upload failed", HttpStatus.BAD_REQUEST);
        }

        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(multipartFileBeingUploaded.getInputStream()))) {

            Optional<List<String>> allLinesOfFileOpt = readAllLinesFromFileReturnListOfString(bufferedReader, httpRequestStartedAt, requestUri, requestIpAddress);

            return
                    (allLinesOfFileOpt.isPresent()) ?
                        insideTryBufferedReaderBlock(allLinesOfFileOpt.get(), requestUri, requestIpAddress, httpRequestStartedAt) :
                        allLinesOfFileAreEmpty
                                .apply(
                                        RequestParams
                                                .builder()
                                                .httpRequestStartedAt(httpRequestStartedAt)
                                                .requestUri(requestUri)
                                                .requestIpAddress(requestIpAddress)
                                                .build(),
                                        auditDatabaseService);

//            return
//                allLinesOfFileOpt.map(allLinesOfFile -> {
//                    return insideTryBufferedReaderBlock(allLinesOfFile, requestUri, requestIpAddress, httpRequestStartedAt);
//                })
//                        .orElseGet(() -> {
//                            --
//                    log.warn("Csv File Processor Controller, during reading the contents of the uploaded file failed. requestUri = {}, requestedIpAddress = {}.", requestUri, requestIpAddress);
//                    auditDatabaseService
//                            .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.FORBIDDEN, requestUri, null, requestIpAddress, null)
//                            .ifPresent(runtimeException -> log.error("CsvFileProcessorController, during reading the contents of the uploaded file failed. requestUri = {}, requestedIpAddress = {}.", runtimeException.getMessage(), requestUri, requestIpAddress));
//                    ResponseEntity<?> responseEntityGeneric = new ResponseEntity<String>("CsvFileProcessorController, during reading the contents of the uploaded file failed. requestUri = "+requestUri+", requestedIpAddress = "+requestIpAddress+".", HttpStatus.FORBIDDEN);
//                    return responseEntityGeneric;
//                });

//            ---
//            // TODO: Bill knows that we could run out of memory here. so in application.yml add the props to limit the maximum file-upload size or maximum payload in bytes here.
//            List<String> allLinesOfFile = new ArrayList<String>();
//            String line = null;
//            while ((line = bufferedReader.readLine()) != null) {
//                allLinesOfFile.add(line);
//            }
//            ---
//            // TODO: Bill knows that we could run out of memory here. so in application.yml add the props to limit the maximum file-upload size or maximum payload in bytes here.
//            List<String> allLinesOfFile = new ArrayList<String>();
//            String line = null;
//            while ((line = bufferedReader.readLine()) != null) {
//                allLinesOfFile.add(line);
//            }
//
//            Either<String, Optional<List<OutputFileServiceDto>>> outputFileServiceDtosEither =
//                csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(allLinesOfFile, requestIpAddress);
//
//            if (outputFileServiceDtosEither.isLeft()) {
//                String errorMessageWhyFailedValidation = outputFileServiceDtosEither.getLeft();
//                log.warn("Csv File Processor Controller, during validation the handling failed. reason here {}, requestedUri = {}, requestIpAddress = {}.", errorMessageWhyFailedValidation, requestUri, requestIpAddress);
//                auditDatabaseService
//                        .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.FORBIDDEN, requestUri, null, requestIpAddress, null)
//                        .ifPresent(runtimeException -> log.error("CsvFileProcessorController during validation handling error occurred = {} and error occurred during persisting audit with error message = {}, requestedUri = {}, requestIpAddress = {}", errorMessageWhyFailedValidation, runtimeException.getMessage(), requestUri, requestIpAddress));
//                return new ResponseEntity<String>(errorMessageWhyFailedValidation, HttpStatus.FORBIDDEN);
//            } else {
//                // the handling was all successful here for the whole process.
//                Optional<List<OutputFileServiceDto>> outputFileServiceDtosOptional =
//                    outputFileServiceDtosEither.get();
//
//                // if the optional is empty, it means that some of the FORMATTING, VALIDATION of the data-points within any particular line failed.
//
//                if (outputFileServiceDtosOptional.isEmpty()) {
//                    log.warn("Csv File Processor Controller, all processed correctly, however resultant output list is empty.");
//                    auditDatabaseService
//                            .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.BAD_REQUEST, requestUri, null, requestIpAddress, null)
//                            .ifPresent(runtimeException -> log.error("CsvFileProcessorController all processed correctly, however resultant output list is empty. it failed during persisting audit logs with error message = {}, requestedUri = {}, requestIpAddress = {}", runtimeException.getMessage(), requestUri, requestIpAddress));
//                    return new ResponseEntity<String>("File Upload failed", HttpStatus.BAD_REQUEST);
//                } else {
//                    List<OutputFileServiceDto> listOfOutputFileServiceDto = outputFileServiceDtosOptional.get();
//                    OutputFileServiceDto firstDto = null;
//                    if (!listOfOutputFileServiceDto.isEmpty()) {
//                        firstDto = listOfOutputFileServiceDto.get(0);
//                    }
//                    String outputThisContent = listOfFileServiceDtoToString.apply(listOfOutputFileServiceDto);
//                    log.info("Csv File Processor Controller, all processed correctly, outputting resultant string content now.");
//                    auditDatabaseService
//                            .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, (firstDto!=null) ? firstDto.getRequestCountryCode(): null, requestIpAddress, (firstDto!=null) ? firstDto.getRequestIspOfProvider() : null)
//                            .ifPresent(runtimeException -> log.error("CsvFileProcessorController all processed correctly but during writing audit logs it failed to persist with error message = {}, requestedUri = {}, requestIpAddress = {}", runtimeException.getMessage(), requestUri, requestIpAddress));
//
//                    byte[] outputThisData = outputThisContent.getBytes();
//                    ByteArrayResource resource = new ByteArrayResource(outputThisData);
//
//                    // TODO: Bill thinks he made a mistake. now, he has returned a .csv file. however i believe that you are asking for .json in the tech test?
//                    return ResponseEntity
//                            .<ByteArrayResource>ok()
//                            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=OutcomeFile.txt")
//                            .contentLength(outputThisData.length)
//                            .contentType(MediaType.TEXT_PLAIN)
//                            .body(resource);
//                }
//            }
        }
        // NOTE: Bill thinks 100% that we don't need the below line. however Unexpected condition arises.
        // NOTE: top priority is a robust server-side endpoint. need to test this carefully and remove.
        catch (Exception e) {
            log.error("Csv File Processor Controller, threw an Exception. check this. exception message is {}", e.getMessage());
            auditDatabaseService
                    .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.BAD_REQUEST, requestUri, null, requestIpAddress, null)
                    .ifPresent(runtimeException -> log.error("CsvFileProcessorController all processed correctly but during writing audit logs it failed to persist with error message = {}, requestedUri = {}, requestIpAddress = {}", runtimeException.getMessage(), requestUri, requestIpAddress));
            return new ResponseEntity<String>("File Upload failed", HttpStatus.BAD_REQUEST);
        }
    }

    private Optional<List<String>> readAllLinesFromFileReturnListOfString(BufferedReader bufferedReader, long httpRequestStartedAt, String requestUri, String requestIpAddress) {
        // TODO: Bill knows that we could run out of memory here. so in application.yml add the props to limit the maximum file-upload size or maximum payload in bytes here.
        try {
            List<String> allLinesOfFile = new ArrayList<String>();
            String line = null;
            while ((line = bufferedReader.readLine()) != null) {
                allLinesOfFile.add(line);
            }
            return Optional.of(allLinesOfFile);
//        } catch (IOException ioe) {
        } catch (Exception exc) {
            log.error("Csv File Processor Controller, threw an Exception. check this. exception message is {}", exc.getMessage());
            auditDatabaseService
                    .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.BAD_REQUEST, requestUri, null, requestIpAddress, null)
                    .ifPresent(runtimeException -> log.error("CsvFileProcessorController all processed correctly but during writing audit logs it failed to persist with error message = {}, requestedUri = {}, requestIpAddress = {}", runtimeException.getMessage(), requestUri, requestIpAddress));
            return Optional.empty();
        }
    }

    private ResponseEntity<?> insideTryBufferedReaderBlock(List<String> allLinesOfFile, String requestUri, String requestIpAddress, long httpRequestStartedAt) {

        Either<String, Optional<List<OutputFileServiceDto>>> outputFileServiceDtosEither =
                csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(allLinesOfFile, requestIpAddress);

        if (outputFileServiceDtosEither.isLeft()) {
            String errorMessageWhyFailedValidation = outputFileServiceDtosEither.getLeft();
            log.warn("Csv File Processor Controller, during validation the handling failed. reason here {}, requestedUri = {}, requestIpAddress = {}.", errorMessageWhyFailedValidation, requestUri, requestIpAddress);
            auditDatabaseService
                    .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.FORBIDDEN, requestUri, null, requestIpAddress, null)
                    .ifPresent(runtimeException -> log.error("CsvFileProcessorController during validation handling error occurred = {} and error occurred during persisting audit with error message = {}, requestedUri = {}, requestIpAddress = {}", errorMessageWhyFailedValidation, runtimeException.getMessage(), requestUri, requestIpAddress));
            return new ResponseEntity<String>(errorMessageWhyFailedValidation, HttpStatus.FORBIDDEN);
        } else {
            // the handling was all successful here for the whole process.
            Optional<List<OutputFileServiceDto>> outputFileServiceDtosOptional =
                    outputFileServiceDtosEither.get();

            // if the optional is empty, it means that some of the FORMATTING, VALIDATION of the data-points within any particular line failed.

            if (outputFileServiceDtosOptional.isEmpty()) {
                log.warn("Csv File Processor Controller, all processed correctly, however resultant output list is empty.");
                auditDatabaseService
                        .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.BAD_REQUEST, requestUri, null, requestIpAddress, null)
                        .ifPresent(runtimeException -> log.error("CsvFileProcessorController all processed correctly, however resultant output list is empty. it failed during persisting audit logs with error message = {}, requestedUri = {}, requestIpAddress = {}", runtimeException.getMessage(), requestUri, requestIpAddress));
                return new ResponseEntity<String>("File Upload failed", HttpStatus.BAD_REQUEST);
            } else {
                List<OutputFileServiceDto> listOfOutputFileServiceDto = outputFileServiceDtosOptional.get();
                OutputFileServiceDto firstDto = null;
                if (!listOfOutputFileServiceDto.isEmpty()) {
                    firstDto = listOfOutputFileServiceDto.get(0);
                }
                String outputThisContent = listOfFileServiceDtoToString.apply(listOfOutputFileServiceDto);
                log.info("Csv File Processor Controller, all processed correctly, outputting resultant string content now.");
                auditDatabaseService
                        .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, (firstDto!=null) ? firstDto.getRequestCountryCode(): null, requestIpAddress, (firstDto!=null) ? firstDto.getRequestIspOfProvider() : null)
                        .ifPresent(runtimeException -> log.error("CsvFileProcessorController all processed correctly but during writing audit logs it failed to persist with error message = {}, requestedUri = {}, requestIpAddress = {}", runtimeException.getMessage(), requestUri, requestIpAddress));

                byte[] outputThisData = outputThisContent.getBytes();
                ByteArrayResource resource = new ByteArrayResource(outputThisData);

                // TODO: Bill thinks he made a mistake. now, he has returned a .csv file. however i believe that you are asking for .json in the tech test?
                return ResponseEntity
                        .<ByteArrayResource>ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=OutcomeFile.txt")
                        .contentLength(outputThisData.length)
                        .contentType(MediaType.TEXT_PLAIN)
                        .body(resource);
            }
        }
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception exc) {
        // NOTE: this is temporary, a catchAll, however, in the main Controller-method we catch all exceptions, so should not really come here?
        log.error("Csv File Processor Controller, came into the Exception handler for generic exception. check this. exception message is {}", exc.getMessage());
        return ResponseEntity.internalServerError().build();
    }
    @ExceptionHandler(ValidationFailedException.class)
    public ResponseEntity<?> handleValidationFailedException(ValidationFailedException validationFailedException) {
        // NOTE: this is temporary, a catchAll, however, in the main Controller-method we catch all exceptions, so should not really come here?
        log.error("Csv File Processor Controller, came into the Exception handler for validation failed exception. check this. exception message is {}", validationFailedException.getMessage());
        return ResponseEntity.internalServerError().build();
    }
}
