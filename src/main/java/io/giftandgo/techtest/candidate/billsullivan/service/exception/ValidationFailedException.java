package io.giftandgo.techtest.candidate.billsullivan.service.exception;

public class ValidationFailedException extends RuntimeException {

    public ValidationFailedException() { }

    public ValidationFailedException(String msg) {
        super(msg);
    }

    public ValidationFailedException(Throwable thr) {
        super(thr);
    }

    public ValidationFailedException(String msg, Throwable thr) {
        super(msg, thr);
    }

    // ETC.
}
