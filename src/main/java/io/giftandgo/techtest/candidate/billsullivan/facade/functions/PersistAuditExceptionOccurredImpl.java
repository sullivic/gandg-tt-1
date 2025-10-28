package io.giftandgo.techtest.candidate.billsullivan.facade.functions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PersistAuditExceptionOccurredImpl implements PersistAuditExceptionOccurredInterface {

    private static final Logger log = LoggerFactory.getLogger(PersistAuditExceptionOccurredImpl.class);

    private static final String LOG_STATEMENT_CONST = "CsvFileProcessorController all processed correctly but during writing audit logs it failed to persist with error message = {}, requestedUri = {}, requestIpAddress = {}";

    @Override
    public void persistAudit(RuntimeException runtimeException, String requestUri, String requestIpAddress) {
        log.error(LOG_STATEMENT_CONST, runtimeException.getMessage(), requestUri, requestIpAddress);
    }
}
