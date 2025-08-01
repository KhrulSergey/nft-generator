package de.stuff.nftgenerator.service;

import de.stuff.nftgenerator.domain.dto.NftMetaplexConfigDto;
import de.stuff.nftgenerator.domain.entity.NftCollection;

public interface NftCollectionLoader {

    NftCollection loadNftCollectionDataFromJson(String collectionMetaDataName, boolean reload);

    void updateCollectionFromBlockChain(String collectionName, String metaplexId, NftMetaplexConfigDto metaplexConfig);
}
