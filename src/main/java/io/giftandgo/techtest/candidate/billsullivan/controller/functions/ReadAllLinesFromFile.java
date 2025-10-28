package io.giftandgo.techtest.candidate.billsullivan.controller.functions;

import io.giftandgo.techtest.candidate.billsullivan.database.AuditDatabaseService;
import io.giftandgo.techtest.candidate.billsullivan.facade.functions.PersistAuditExceptionOccurredImpl;
import io.giftandgo.techtest.candidate.billsullivan.facade.functions.PersistAuditExceptionOccurredInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReadAllLinesFromFile implements ReadAllLinesFromFileInterface {

    private static final Logger log = LoggerFactory.getLogger(ReadAllLinesFromFile.class);

    public final AuditDatabaseService auditDatabaseService;
    private final PersistAuditExceptionOccurredInterface persistAuditExceptionOccurred = new PersistAuditExceptionOccurredImpl();

    public ReadAllLinesFromFile(AuditDatabaseService auditDatabaseService) {
        this.auditDatabaseService = auditDatabaseService;
    }

    @Override
    public Optional<List<String>> readAllReturnListOfString(BufferedReader bufferedReader, long httpRequestStartedAt, String requestUri, String requestIpAddress) {
        // NOTE: Bill knows that we could run out of memory here. so in application.yml add the props to limit the maximum file-upload size or maximum payload in bytes here.
        try {
            List<String> allLinesOfFile = new ArrayList<String>();
            String line = null;
            while ((line = bufferedReader.readLine()) != null) {
                allLinesOfFile.add(line);
            }
            return Optional.of(allLinesOfFile);
        } catch (Exception exc) {
            log.error("Csv File Processor Controller, threw an Exception. check this. exception message is {}", exc.getMessage());
            auditDatabaseService
                    .trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.BAD_REQUEST, requestUri, null, requestIpAddress, null)
                    .ifPresent(runtimeException -> persistAuditExceptionOccurred.persistAudit(runtimeException, requestUri, requestIpAddress));
            return Optional.empty();
        }
    }
}
