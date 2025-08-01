package de.stuff.nftgenerator.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
public class NftMetaplexConfigDto {

    @NotNull
    @JsonProperty("program")
    private NftMetaplexProgramDto programData;

    @NotEmpty
    @JsonProperty("items")
    private Map<Integer, @Valid NftMetaplexResourceInfoDto> resourceList;

    @JsonProperty("env")
    private String environment;

    @JsonProperty("cacheName")
    private String cacheName;

    @JsonProperty("authority")
    private String creatorWalletAddress;

    @SuperBuilder
    @NoArgsConstructor
    @Data
    public static class NftMetaplexProgramDto {
        @JsonProperty("uuid")
        private String programUUID;

        @JsonProperty("config")
        private String configUUID;
    }

    @SuperBuilder
    @NoArgsConstructor
    @Data
    public static class NftMetaplexResourceInfoDto {

        @NotNull
        @JsonProperty("link")
        private String resourceChainMetadataLink;

        @NotNull
        @JsonProperty("name")
        private String resourceName;

        @JsonProperty("onChain")
        private Boolean resourceActiveStatus;
    }
}
