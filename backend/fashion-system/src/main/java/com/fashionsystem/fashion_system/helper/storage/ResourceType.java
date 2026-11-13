package com.fashionsystem.fashion_system.helper.storage;

/** Cloudinary resource categories supported by the shared storage helper. */
public enum ResourceType {
    IMAGE("image"),
    VIDEO("video"),
    RAW("raw");

    private final String cloudinaryValue;

    ResourceType(String cloudinaryValue) {
        this.cloudinaryValue = cloudinaryValue;
    }

    public String cloudinaryValue() {
        return cloudinaryValue;
    }
}
