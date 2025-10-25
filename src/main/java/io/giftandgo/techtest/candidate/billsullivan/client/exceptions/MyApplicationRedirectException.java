package io.giftandgo.techtest.candidate.billsullivan.client.exceptions;

public class MyApplicationRedirectException extends RuntimeException {

    public MyApplicationRedirectException() { }

    public MyApplicationRedirectException(String msg) {
        super(msg);
    }

    public MyApplicationRedirectException(Throwable thr) {
        super(thr);
    }

    public MyApplicationRedirectException(String msg, Throwable thr) {
        super(msg, thr);
    }

    // ETC.
}
