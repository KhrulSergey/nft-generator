package de.stuff.nftgenerator.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@Data
public class NftCollectionFilters {

    List<NftAssetCategoryDto> nftAssetCategories;

    Map<Long, Long> assetCountResourceCountMap;
}
