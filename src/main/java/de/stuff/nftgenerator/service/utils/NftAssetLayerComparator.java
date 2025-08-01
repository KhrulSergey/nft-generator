package de.stuff.nftgenerator.service.utils;

import de.stuff.nftgenerator.domain.dto.NftAssetDto;

import java.util.Comparator;

public class NftAssetLayerComparator implements Comparator<NftAssetDto> {

    public int compare(NftAssetDto a1, NftAssetDto a2) {
        if (a1.getCategoryLayerPriority().equals(a2.getCategoryLayerPriority())) {
            return 0;
        }
        if (a1.getCategoryLayerPriority() > a2.getCategoryLayerPriority()) {
            return 1;
        } else {
            return -1;
        }
    }
}
