package de.stuff.nftgenerator.repository;

import de.stuff.nftgenerator.domain.entity.NftCollection;
import de.stuff.nftgenerator.domain.entity.NftResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.LinkedList;
import java.util.List;


public interface NftResourceRepository extends JpaRepository<NftResource, Long>,
        JpaSpecificationExecutor<NftResource> {

    LinkedList<NftResource> findAllByRelatedCollectionOrderByIndex(NftCollection collection);

    Page<NftResource> findAllByRelatedCollection_Name(Pageable pageable, String collectionName);

    @Query("select r from NftResource r left join r.assetList al where r.relatedCollection.name like :collectionName and r.countNonDefaultAsset = :nonDefaultAsset and al.id in :assetIdList group by r.id having count(r) = :assetIdListSize ")
    Page<NftResource> findResourcesByCollectionAndAssetListInAndNonDefaultAssetCount(@Param("collectionName") String collectionName,
                                                                                     @Param("nonDefaultAsset") Long nonDefaultAsset,
                                                                                     @Param("assetIdList") List<Long> assetIdList,
                                                                                     @Param("assetIdListSize") long assetIdListSize,
                                                                                     Pageable pageable);

    Page<NftResource> findAllByRelatedCollection_NameAndCountNonDefaultAsset(Pageable pageable,
                                                                             String collectionName,
                                                                             Long assetCount);

    @Query("select r from NftResource r left join r.assetList al where r.relatedCollection.name like :collectionName and al.id in :assetIdList group by r.id having count(r) = :assetIdListSize ")
    Page<NftResource> findResourcesByCollectionAndAssetListIn(@Param("collectionName") String collectionName,
                                                              @Param("assetIdList") List<Long> assetIdList,
                                                              @Param("assetIdListSize") long assetIdListSize,
                                                              Pageable pageable);
}
