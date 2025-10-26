package io.giftandgo.techtest.candidate.billsullivan.client.exceptions;

public class MyApplicationInformationalException extends RuntimeException {


    public MyApplicationInformationalException() { }

    public MyApplicationInformationalException(String msg) {
        super(msg);
    }

    public MyApplicationInformationalException(Throwable thr) {
        super(thr);
    }

    public MyApplicationInformationalException(String msg, Throwable thr) {
        super(msg, thr);
    }

    // ETC.
}
