package de.stuff.nftgenerator.repository;

import de.stuff.nftgenerator.domain.entity.NftAssetCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;


public interface NftAssetCategoryRepository extends JpaRepository<NftAssetCategory, Long>,
        JpaSpecificationExecutor<NftAssetCategory> {

    NftAssetCategory findByName(String name);

    List<NftAssetCategory> findAllByRelatedCollection_Name(String collectionName);
}
