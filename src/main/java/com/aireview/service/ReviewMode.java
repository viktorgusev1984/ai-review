package com.aireview.service;

public enum ReviewMode {
    FULL("full review"),
    INLINE("inline review"),
    CONTEXT("context review"),
    SUMMARY("summary review"),
    INLINE_REPLY("inline reply"),
    SUMMARY_REPLY("summary reply");

    private final String displayName;

    ReviewMode(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
