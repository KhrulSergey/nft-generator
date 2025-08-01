package de.stuff.nftgenerator.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class NftResourceCreatorDto {
    private String name;

    @JsonProperty("address")
    private String walletAddress;

    @JsonProperty("share")
    private Integer shareRating;
}
