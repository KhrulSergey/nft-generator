package de.stuff.nftgenerator.repository;

import de.stuff.nftgenerator.domain.entity.NftUniquenessCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface NftUniquenessCategoryRepository extends JpaRepository<NftUniquenessCategory, Long>,
        JpaSpecificationExecutor<NftUniquenessCategory> {

    NftUniquenessCategory findByName(String name);

}
