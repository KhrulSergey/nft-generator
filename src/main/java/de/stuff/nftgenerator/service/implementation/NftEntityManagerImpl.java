package de.stuff.nftgenerator.service.implementation;

import de.stuff.nftgenerator.domain.entity.*;
import de.stuff.nftgenerator.repository.*;
import de.stuff.nftgenerator.domain.entity.*;
import de.stuff.nftgenerator.repository.*;
import de.stuff.nftgenerator.service.NftEntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.ObjectUtils.isNotEmpty;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service("nftEntityManager")
public class NftEntityManagerImpl implements NftEntityManager {

    private final NftAssetRepository nftAssetRepository;
    private final NftAssetCategoryRepository nftAssetCategoryRepository;
    private final NftSkinTypeRepository nftSkinTypeRepository;
    private final NftUniquenessCategoryRepository nftUniquenessCategoryRepository;
    private final NftCollectionRepository nftCollectionRepository;
    private final NftResourceRepository nftResourceRepository;

    @Override
    public NftAssetCategory getCategoryByName(String name) {
        return nftAssetCategoryRepository.findByName(name);
    }

    @Override
    public NftSkinType getSkinTypeByName(String name) {
        return nftSkinTypeRepository.findByName(name);
    }

    @Override
    public NftUniquenessCategory getUniquenessCategoryByName(String name) {
        return nftUniquenessCategoryRepository.findByName(name);
    }

    @Override
    public NftCollection getCollection(String collectionName) {
        return nftCollectionRepository.findByName(collectionName);
    }

    @Override
    public NftCollection saveCollection(@Valid NftCollection collection) {
        List<NftAssetCategory> assetCategoryList = collection.getAssetCategoryList()
                .stream().peek(c -> c.setRelatedCollection(collection)).collect(Collectors.toList());
        collection.setAssetCategoryList(assetCategoryList);
        List<NftSkinType> skinTypeList = collection.getNftSkinTypeList()
                .stream().peek(c -> c.setRelatedCollection(collection)).collect(Collectors.toList());
        collection.setNftSkinTypeList(skinTypeList);
        List<NftUniquenessCategory> uniquenessCategoryList = collection.getUniquenessCategoryList()
                .stream().peek(c -> c.setRelatedCollection(collection)).collect(Collectors.toList());
        collection.setUniquenessCategoryList(uniquenessCategoryList);
        return nftCollectionRepository.save(collection);
    }

    @Override
    public void removeCollection(NftCollection collection) {
        nftCollectionRepository.delete(collection);
        nftCollectionRepository.flush();
    }

    @Override
    public int getAssetListSizeByCategory(NftAssetCategory category) {
        return nftAssetRepository.countByCategory(category);
    }

    @Override
    public int getAssetListSizeByCollection(NftCollection collection) {
        return nftAssetRepository.countByRelatedCollection(collection);
    }

    @Override
    public NftAsset saveAsset(@Valid NftAsset asset) {
        return nftAssetRepository.save(asset);
    }

    @Override
    public List<NftAsset> saveAssetList(@Valid List<NftAsset> assetList) {
        return nftAssetRepository.saveAll(assetList);
    }

    @Override
    public List<NftAssetCategory> getCategoryListByCollectionName(String collectionName) {
        return nftAssetCategoryRepository.findAllByRelatedCollection_Name(collectionName);
    }

    @Override
    public Integer getTotalAssetUniquenessWeightByCategory(Long assetCategoryId) {
        return nftAssetRepository.calculateTotalUniquenessByCategory(assetCategoryId);
    }

    @Override
    public Page<NftResource> getResources(Pageable pageable, String collectionName, List<Long> assetIdList, Long assetCount) {

        boolean needToFilterByAsset = isNotEmpty(assetIdList);
        boolean needToFilterByAssetCount = nonNull(assetCount);

        if (needToFilterByAsset && needToFilterByAssetCount) {
            return nftResourceRepository.findResourcesByCollectionAndAssetListInAndNonDefaultAssetCount(collectionName,
                    assetCount, assetIdList, assetIdList.size(), pageable);
        } else if (needToFilterByAsset) {
            return nftResourceRepository
                    .findResourcesByCollectionAndAssetListIn(collectionName, assetIdList, assetIdList.size(), pageable);
        } else if (needToFilterByAssetCount) {
            return nftResourceRepository
                    .findAllByRelatedCollection_NameAndCountNonDefaultAsset(pageable, collectionName, assetCount);
        }
        return nftResourceRepository.findAllByRelatedCollection_Name(pageable, collectionName);
    }

    public NftAsset getAssetByCategoryNameAndAssetName(String categoryName, String assetName) {
        return nftAssetRepository.findByCategory_NameAndName(categoryName, assetName);
    }

    public Long getAssetIdListByCategoryNameAndAssetName(String categoryName, String assetName) {
        return nftAssetRepository.findIdByCategoryNameAndAssetName(categoryName, assetName);
    }

    public List<NftResource> getOrderedResourceListByCollection(NftCollection collection) {
        return nftResourceRepository.findAllByRelatedCollectionOrderByIndex(collection);
    }
}
