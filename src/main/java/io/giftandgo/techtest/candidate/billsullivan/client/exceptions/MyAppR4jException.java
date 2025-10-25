package io.giftandgo.techtest.candidate.billsullivan.client.exceptions;

public class MyAppR4jException extends RuntimeException {

    public MyAppR4jException() { }

    public MyAppR4jException(String msg) {
        super(msg);
    }

    public MyAppR4jException(Throwable thr) {
        super(thr);
    }

    public MyAppR4jException(String msg, Throwable thr) {
        super(msg, thr);
    }

    // ETC.
}