package com.ps13.occasion.occasion;

public enum LanguageCode {
    EN("English"),
    HI("Hindi"),
    HINGLISH("Hinglish");

    private final String displayName;

    LanguageCode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
