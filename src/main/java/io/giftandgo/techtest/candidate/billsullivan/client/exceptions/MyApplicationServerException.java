package io.giftandgo.techtest.candidate.billsullivan.client.exceptions;

public class MyApplicationServerException extends RuntimeException {

    public MyApplicationServerException() { }

    public MyApplicationServerException(String msg) {
        super(msg);
    }

    public MyApplicationServerException(Throwable thr) {
        super(thr);
    }

    public MyApplicationServerException(String msg, Throwable thr) {
        super(msg, thr);
    }

    // ETC.
}
