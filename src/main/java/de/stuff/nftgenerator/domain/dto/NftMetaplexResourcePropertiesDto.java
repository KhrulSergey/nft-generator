package de.stuff.nftgenerator.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import de.stuff.nftgenerator.domain.enums.NftResourceCategoryType;
import de.stuff.nftgenerator.service.utils.NftResourceCategoryTypeSerializer;
import lombok.Data;

import java.util.List;

@Data
public class NftMetaplexResourcePropertiesDto {
    // Object array, where an object should contain the uri and type of the file that is part of the asset. The type
    // should match the file extension. The array will also include files specified in image and animation_url fields,
    // and any other that are associated with the asset. You may use the ?ext={file_extension} query to provide
    // information on the file type.
    @JsonProperty("files")
    private List<NftMetaplexResourceFileInfoDto> resourceFiles;

    @JsonSerialize(using = NftResourceCategoryTypeSerializer.class)
    @JsonProperty("category")
    private NftResourceCategoryType resourceCategory;

    // !!Check that sum of resourceCreator.shareRating = 100
    @JsonProperty("creators")
    private List<NftResourceCreatorDto> resourceCreators;
}
