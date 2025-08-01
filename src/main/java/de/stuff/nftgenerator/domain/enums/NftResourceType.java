package de.stuff.nftgenerator.domain.enums;

import java.util.List;

public enum NftResourceType {
    PNG("png", NftResourceCategoryType.IMAGE),
    GIF("gif", NftResourceCategoryType.IMAGE),
    JPG("jpg", NftResourceCategoryType.IMAGE),

    MP4("mp4", NftResourceCategoryType.VIDEO),
    MOV("mov", NftResourceCategoryType.VIDEO),

    MP3("mp3", NftResourceCategoryType.AUDIO),
    FLAC("flac", NftResourceCategoryType.AUDIO),
    WAV("wav", NftResourceCategoryType.AUDIO),

    MODELS_3D("3D MODELS", NftResourceCategoryType.VR),
    GLB("GLB", NftResourceCategoryType.VR),
    GLTF("GLTF", NftResourceCategoryType.VR),
    ;

    private final String formatName;
    private final NftResourceCategoryType categoryType;

    NftResourceType(String formatName, NftResourceCategoryType categoryType) {
        this.formatName = formatName;
        this.categoryType = categoryType;
    }

    public static NftResourceType getByFormatName(String formatName) {
        return List.of(NftResourceType.values()).parallelStream()
                .filter(c -> c.formatName.equalsIgnoreCase(formatName)).findFirst().orElse(null);
    }

    public static NftResourceType getByDisplayName(String displayName) {
        String formatName = displayName.split("/")[1];
        return getByFormatName(formatName);
    }

    public String getDisplayName() {
        return this.categoryType.getDisplayName() + "/" + this.formatName;
    }

    public String getFormatName() {
        return this.formatName;
    }

    public NftResourceCategoryType getCategoryType() {
        return this.categoryType;
    }
}
