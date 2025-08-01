package de.stuff.nftgenerator.service;

import de.stuff.nftgenerator.domain.entity.*;
import de.stuff.nftgenerator.domain.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import javax.validation.Valid;
import java.util.List;

public interface NftEntityManager {

    NftCollection getCollection(String collectionName);

    NftCollection saveCollection(NftCollection collection);

    void removeCollection(NftCollection collection);

    NftAssetCategory getCategoryByName(String name);

    NftSkinType getSkinTypeByName(String name);

    NftUniquenessCategory getUniquenessCategoryByName(String name);

    int getAssetListSizeByCategory(NftAssetCategory category);

    int getAssetListSizeByCollection(NftCollection collection);

    NftAsset saveAsset(@Valid NftAsset asset);

    List<NftAsset> saveAssetList(List<NftAsset> assetList);

    List<NftAssetCategory> getCategoryListByCollectionName(String collectionName);

    Integer getTotalAssetUniquenessWeightByCategory(Long assetCategoryId);

    Page<NftResource> getResources(Pageable pageable, String collectionName, List<Long> assetIdList, Long assetCount);
}
