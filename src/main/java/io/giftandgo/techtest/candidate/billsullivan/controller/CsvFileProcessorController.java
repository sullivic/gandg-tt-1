package io.giftandgo.techtest.candidate.billsullivan.controller;

import io.giftandgo.techtest.candidate.billsullivan.controller.dto.RequestParams;
import io.giftandgo.techtest.candidate.billsullivan.controller.functions.*;
import io.giftandgo.techtest.candidate.billsullivan.database.AuditDatabaseService;
import io.giftandgo.techtest.candidate.billsullivan.facade.CsvFileProcessorFacade;
import io.giftandgo.techtest.candidate.billsullivan.facade.functions.PersistAuditExceptionOccurredImpl;
import io.giftandgo.techtest.candidate.billsullivan.facade.functions.PersistAuditExceptionOccurredInterface;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import java.io.*;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@Controller
public class CsvFileProcessorController {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private static final String FILE_UPLOAD_FAILED_CONST = "File Upload failed";

    private final CsvFileProcessorFacade csvFileProcessorFacade;
    private final AuditDatabaseService auditDatabaseService;

    private final Function<RequestParams, ResponseEntity<?>> handleAllLinesOfUploadedFileAreEmpty;
    private final PersistAuditExceptionOccurredInterface persistAuditExceptionOccurred = new PersistAuditExceptionOccurredImpl();
    private final ReadAllLinesFromFileInterface readAllLinesFromFile;
    private final String multipartUploadedFilename;

    public CsvFileProcessorController(
            CsvFileProcessorFacade csvFileProcessorFacade,
            AuditDatabaseService auditDatabaseService,
            @Value("${spring.gift-and-go.ipapi.controller.csv-file-processor-controller.multipart-uploaded-filename}") String multipartUploadedFilename
    ) {
        this.csvFileProcessorFacade = csvFileProcessorFacade;
        this.auditDatabaseService = auditDatabaseService;
        this.handleAllLinesOfUploadedFileAreEmpty = new HandleAllLinesOfUploadedFileAreEmpty(this.auditDatabaseService);
        this.readAllLinesFromFile = new ReadAllLinesFromFile(this.auditDatabaseService);
        this.multipartUploadedFilename = multipartUploadedFilename;
    }

    @RequestMapping(name = "/api/file-content", value = "/api/file-content", method = RequestMethod.POST, consumes = "multipart/form-data", produces = "text/plain")
    public ResponseEntity<?> processingTheFileEndpoint(HttpServletRequest request, HttpServletResponse response) {

        String requestUri = request.getRequestURI();
        String requestIpAddress = request.getRemoteAddr();
        long httpRequestStartedAt = System.currentTimeMillis();

        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        MultipartFile multipartFileBeingUploaded = multipartRequest.getFile(this.multipartUploadedFilename);

        if (multipartFileBeingUploaded==null) {
            log.error("CsvFileProcessorController methodName=processingTheFileEndpoint(), requestedUri = {}, requestIpAddress = {}, File upload(incoming data) failed. lets log this.", requestUri, requestIpAddress);
            auditDatabaseService
                    .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.BAD_REQUEST, requestUri, null, requestIpAddress, null)
                    .ifPresent(runtimeException -> log.error("CsvFileProcessorController could not successfully save the Audit record exception with message = {}, requestedUri = {}, requestIpAddress = {}", runtimeException.getMessage(), requestUri, requestIpAddress));
            return new ResponseEntity<String>(FILE_UPLOAD_FAILED_CONST, HttpStatus.BAD_REQUEST);
        }

        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(multipartFileBeingUploaded.getInputStream()))) {

            Optional<List<String>> allLinesOfFileOpt = this.readAllLinesFromFile.readAllReturnListOfString(bufferedReader, httpRequestStartedAt, requestUri, requestIpAddress);

            return
                    (allLinesOfFileOpt.isPresent()) ?
                        csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfFileOpt.get(), requestUri, requestIpAddress, httpRequestStartedAt) :
                        this.handleAllLinesOfUploadedFileAreEmpty
                                .apply(RequestParams
                                                .builder()
                                                .httpRequestStartedAt(httpRequestStartedAt)
                                                .requestUri(requestUri)
                                                .requestIpAddress(requestIpAddress)
                                                .build());
        }
        // NOTE: Bill thinks 100% that we don't need the below line. however Unexpected condition arises.
        // NOTE: top priority is a robust server-side endpoint. need to test this carefully and remove.
        catch (Exception e) {
            log.error("Csv File Processor Controller, threw an Exception. check this. exception message is {}", e.getMessage());
            auditDatabaseService
                    .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.BAD_REQUEST, requestUri, null, requestIpAddress, null)
                    .ifPresent(runtimeException -> this.persistAuditExceptionOccurred.persistAudit(runtimeException, requestUri, requestIpAddress));
            return new ResponseEntity<String>(FILE_UPLOAD_FAILED_CONST, HttpStatus.BAD_REQUEST);
        }
    }
}
