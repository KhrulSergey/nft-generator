package de.stuff.nftgenerator.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class NftMetaplexCollectionInfoDto {

    private String name;

    @JsonProperty("family")
    private String familyName;
}
