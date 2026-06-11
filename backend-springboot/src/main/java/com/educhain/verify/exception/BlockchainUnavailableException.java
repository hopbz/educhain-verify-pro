package com.educhain.verify.exception;

public class BlockchainUnavailableException extends RuntimeException {
    public BlockchainUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public BlockchainUnavailableException(String message) {
        super(message);
    }
}
