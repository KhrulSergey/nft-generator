package de.stuff.nftgenerator.repository;

import de.stuff.nftgenerator.domain.entity.NftCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;


public interface NftCollectionRepository extends JpaRepository<NftCollection, Long>,
        JpaSpecificationExecutor<NftCollection> {

    NftCollection findByName(String name);
}
