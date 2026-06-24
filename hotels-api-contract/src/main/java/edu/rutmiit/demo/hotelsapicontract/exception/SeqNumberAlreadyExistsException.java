package edu.rutmiit.demo.hotelsapicontract.exception;

public class SeqNumberAlreadyExistsException extends RuntimeException {
    public SeqNumberAlreadyExistsException(Integer seqNumber) {
        super("Room with seqNumber=" + seqNumber + " already exists");
    }
}