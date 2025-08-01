package de.stuff.nftgenerator.repository;

import de.stuff.nftgenerator.domain.entity.NftSkinType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface NftSkinTypeRepository extends JpaRepository<NftSkinType, Long>,
        JpaSpecificationExecutor<NftSkinType> {

    NftSkinType findByName(String name);
}
