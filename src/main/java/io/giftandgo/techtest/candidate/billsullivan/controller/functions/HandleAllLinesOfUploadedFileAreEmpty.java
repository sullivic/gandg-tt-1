package io.giftandgo.techtest.candidate.billsullivan.controller.functions;

import io.giftandgo.techtest.candidate.billsullivan.controller.dto.RequestParams;
import io.giftandgo.techtest.candidate.billsullivan.database.AuditDatabaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.function.Function;

public class HandleAllLinesOfUploadedFileAreEmpty implements Function<RequestParams, ResponseEntity<?>> {

    private static final Logger log = LoggerFactory.getLogger(HandleAllLinesOfUploadedFileAreEmpty.class);

    private final AuditDatabaseService auditDatabaseService;

    public HandleAllLinesOfUploadedFileAreEmpty(AuditDatabaseService auditDatabaseService) {
        this.auditDatabaseService = auditDatabaseService;
    }

    @Override
    public ResponseEntity<?> apply(RequestParams requestParams) {

        long httpRequestStartedAt = requestParams.getHttpRequestStartedAt();
        String requestUri = requestParams.getRequestUri();
        String requestIpAddress = requestParams.getRequestIpAddress();

        log.warn("Csv File Processor Controller, during reading the contents of the uploaded file failed. requestUri = {}, requestedIpAddress = {}.", requestUri, requestIpAddress);
        auditDatabaseService
                .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.FORBIDDEN, requestUri, null, requestIpAddress, null)
                .ifPresent(runtimeException -> log.error("CsvFileProcessorController, during reading the contents of the uploaded file failed with error message = {}. requestUri = {}, requestedIpAddress = {}.", runtimeException.getMessage(), requestUri, requestIpAddress));
        return new ResponseEntity<String>("CsvFileProcessorController, during reading the contents of the uploaded file failed. requestUri = "+requestUri+", requestedIpAddress = "+requestIpAddress+".", HttpStatus.FORBIDDEN);
    }
}
