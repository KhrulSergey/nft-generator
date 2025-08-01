package de.stuff.nftgenerator.service.utils;

import com.fasterxml.jackson.databind.util.StdConverter;
import de.stuff.nftgenerator.domain.entity.NftAssetCategory;
import de.stuff.nftgenerator.repository.NftAssetCategoryRepository;


public class DeserializerNftCategoryJsonConverter extends StdConverter<String, NftAssetCategory> {

    private NftAssetCategoryRepository categoryRepository;

    public DeserializerNftCategoryJsonConverter(NftAssetCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public NftAssetCategory convert(String value) {
        return categoryRepository.findByName(value);
    }
}
