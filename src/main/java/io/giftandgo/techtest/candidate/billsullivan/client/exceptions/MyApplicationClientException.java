package io.giftandgo.techtest.candidate.billsullivan.client.exceptions;

public class MyApplicationClientException extends RuntimeException {

    public MyApplicationClientException() { }

    public MyApplicationClientException(String msg) {
        super(msg);
    }

    public MyApplicationClientException(Throwable thr) {
        super(thr);
    }

    public MyApplicationClientException(String msg, Throwable thr) {
        super(msg, thr);
    }

    // ETC.
}
