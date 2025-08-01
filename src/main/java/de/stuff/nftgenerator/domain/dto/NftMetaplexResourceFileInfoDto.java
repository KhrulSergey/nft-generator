package de.stuff.nftgenerator.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import de.stuff.nftgenerator.domain.enums.NftResourceType;
import de.stuff.nftgenerator.service.utils.NftResourceTypeDeserializer;
import de.stuff.nftgenerator.service.utils.NftResourceTypeSerializer;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@NoArgsConstructor
@Data
public class NftMetaplexResourceFileInfoDto {
    //URI to the external JSON representing the asset ->> linked in the single NFT view
    //url or file name (or path if folder of json doesn't match) to resource
    @JsonProperty("uri")
    private String resourceFileUri;

    // e.g. "image/png"
    @JsonProperty("type")
    @JsonSerialize(using = NftResourceTypeSerializer.class)
    @JsonDeserialize(using = NftResourceTypeDeserializer.class)
    private NftResourceType resourceType;

    @Builder.Default
    @JsonProperty("cdn")
    private Boolean cdnSign = false;

    //TODO ?ext={file_extension}
}
