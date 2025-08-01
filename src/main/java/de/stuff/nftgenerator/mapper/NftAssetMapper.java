package de.stuff.nftgenerator.mapper;


import de.stuff.nftgenerator.domain.dto.NftAssetDto;
import de.stuff.nftgenerator.domain.entity.NftAsset;
import de.stuff.nftgenerator.service.NftEntityManager;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class NftAssetMapper {

    @Autowired
    protected NftEntityManager nftEntityManager;

    @Named("fromDto")
    @Mapping(target = "category", expression = "java(nftEntityManager.getCategoryByName(dto.getCategory()))")
    @Mapping(target = "skinType", expression = "java(nftEntityManager.getSkinTypeByName(dto.getSkinType()))")
    @Mapping(target = "uniqueness", expression = "java(nftEntityManager.getUniquenessCategoryByName(dto.getUniqueness()))")
    @Mapping(target = "relatedCollection", ignore = true)
    public abstract NftAsset fromDto(NftAssetDto dto);

    @IterableMapping(qualifiedByName = "fromDto")
    public abstract List<NftAsset> fromDto(List<NftAssetDto> dto);

    @Named("toDto")
    @Mapping(target = "category", source = "entity.category.name")
    @Mapping(target = "skinType", source = "entity.skinType.name")
    @Mapping(target = "categoryLayerPriority", source = "entity.category.layerPriority")
    @Mapping(target = "relatedCollection", source = "entity.relatedCollection.name")
    @Mapping(target = "uniqueness", source = "entity.uniqueness.name")
    public abstract NftAssetDto toDto(NftAsset entity);

    @IterableMapping(qualifiedByName = "toDto")
    public abstract List<NftAssetDto> toDto(List<NftAsset> dto);
}
