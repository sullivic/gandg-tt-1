package io.giftandgo.techtest.candidate.billsullivan.controller.functions;

public interface PersistAuditExceptionOccurredInterface {
    void persistAudit(RuntimeException runtimeException, String requestUri, String requestIpAddress);
}
