package de.stuff.nftgenerator.service;

import de.stuff.nftgenerator.domain.entity.NftCollection;

public interface MediaGenerator {

    NftCollection generateResourceCollection(String collectionName);

//    NftCollection recalculateRarityResourceCollection(String collectionName);
}
