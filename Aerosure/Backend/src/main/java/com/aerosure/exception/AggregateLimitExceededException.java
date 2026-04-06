package com.aerosure.exception;

public class AggregateLimitExceededException extends AerosureException {
    public AggregateLimitExceededException(String message) {
        super(message);
    }
}
