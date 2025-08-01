package de.stuff.nftgenerator.domain.dto;

import lombok.Data;

import java.util.List;

@Data
public class NftAssetCategoryDto {

    private String name;

    private String folderPath;

    private Integer layerPriority;

    private Integer weightOnSkin;

    private String relatedCollection;

    private List<NftAssetDto> nftAssetList;

    private Integer totalAssetUniquenessWeight;
}
