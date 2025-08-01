package de.stuff.nftgenerator.service;

import de.stuff.nftgenerator.domain.entity.NftCollection;

public interface NftCollectionStatisticService {

    NftCollection calculateRarity(String collectionName);

    NftCollection normalizeRarity(String collectionName);

    NftCollection calculateRarity(NftCollection collection);
}
