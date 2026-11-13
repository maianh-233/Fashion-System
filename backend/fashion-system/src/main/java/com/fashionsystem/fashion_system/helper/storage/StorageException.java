package com.fashionsystem.fashion_system.helper.storage;

/** Stable exception boundary that hides storage-provider implementation errors. */
public class StorageException extends RuntimeException {
    public StorageException(String message) { super(message); }
    public StorageException(String message, Throwable cause) { super(message, cause); }
}
