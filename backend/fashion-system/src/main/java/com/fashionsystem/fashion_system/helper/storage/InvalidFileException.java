package com.fashionsystem.fashion_system.helper.storage;

/** Raised when a file does not satisfy the shared upload policy. */
public class InvalidFileException extends StorageException {
    public InvalidFileException(String message) { super(message); }
}
