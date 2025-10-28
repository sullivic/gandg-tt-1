package io.giftandgo.techtest.candidate.billsullivan.facade.functions;

public interface PersistAuditExceptionOccurredInterface {
    void persistAudit(RuntimeException runtimeException, String requestUri, String requestIpAddress);
}
