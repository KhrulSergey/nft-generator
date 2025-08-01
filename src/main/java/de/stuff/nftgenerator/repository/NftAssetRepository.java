package de.stuff.nftgenerator.repository;

import de.stuff.nftgenerator.domain.entity.NftAsset;
import de.stuff.nftgenerator.domain.entity.NftAssetCategory;
import de.stuff.nftgenerator.domain.entity.NftCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NftAssetRepository extends JpaRepository<NftAsset, Long>,
        JpaSpecificationExecutor<NftAsset> {
    List<NftAsset> findAllByCategory(NftAssetCategory category);

    int countByCategory(NftAssetCategory category);

    int countByRelatedCollection(NftCollection collection);

    NftAsset findByCategory_NameAndName(String categoryName, String assetName);

    @Query(value = "select a.id from NftAsset a where a.category.name like :categoryName and a.name like :assetName")
    Long findIdByCategoryNameAndAssetName(@Param("categoryName") String categoryName,
                                          @Param("assetName") String assetName);

    @Query(value = "select sum(a.uniqueness.value) from NftAsset a where a.category.id = :categoryId")
    Integer calculateTotalUniquenessByCategory(@Param("categoryId") Long categoryId);
}
