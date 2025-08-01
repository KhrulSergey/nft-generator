package de.stuff.nftgenerator.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class NftMetaplexAssetDto {

    @JsonProperty("trait_type")
    private String assetCategoryName;

    @JsonProperty("value")
    private String assetName;

    // e.g. "Date" - will display the value as a date, use a unix timestamp to specify it
    @JsonProperty("display_type")
    private String displayType = "String";

    //if the value is also a number, it will be displayed as a bar chart with a maximum value
    @JsonProperty("max_value")
    private Integer maxValue;

    // if the asset is part of a collection, this number represents the total count of other assets with the same trait type and value
    @JsonProperty("trait_count")
    private Integer assetListSizeInCategory = 1;
}
