package de.stuff.nftgenerator.mapper;


import de.stuff.nftgenerator.domain.dto.NftAssetCategoryDto;
import de.stuff.nftgenerator.domain.entity.NftAssetCategory;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = {NftAssetMapper.class})
public interface NftAssetCategoryMapper {

    @Named("toDto")
    @Mapping(target = "relatedCollection", source = "entity.relatedCollection.name")
    NftAssetCategoryDto toDto(NftAssetCategory entity);

    @IterableMapping(qualifiedByName = "toDto")
    List<NftAssetCategoryDto> toDto(List<NftAssetCategory> dto);
}
