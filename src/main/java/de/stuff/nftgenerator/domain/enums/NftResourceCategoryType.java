package de.stuff.nftgenerator.domain.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum NftResourceCategoryType {
    IMAGE("image"),
    VIDEO("video"),
    AUDIO("audio"),
    VR("vr");

    @JsonValue
    private final String displayName;

    NftResourceCategoryType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return this.displayName;
    }
}
