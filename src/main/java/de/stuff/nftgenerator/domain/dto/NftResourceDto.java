package de.stuff.nftgenerator.domain.dto;

import de.stuff.nftgenerator.domain.enums.NftResourceType;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class NftResourceDto {

    private String name;

    private Integer index;

    private String guid;

    private String fileName;

    private String filePath;

    private NftResourceType type;

    private String description;

    private Integer rankCommon;

    private Integer rankWeighted;

    private Double rarityScoreCommon;

    private Double rarityScoreWeighted;

    private String relatedCollection;

    private List<NftAssetDto> assetList;

    private Long countNonDefaultAsset;

    private Map<String, Double> skinTypeCompositionMap;

    private Map<String, Double> colorsCompositionMap;
}
