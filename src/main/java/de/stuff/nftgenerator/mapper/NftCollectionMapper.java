package de.stuff.nftgenerator.mapper;


import de.stuff.nftgenerator.domain.dto.NftPrintableCollectionDto;
import de.stuff.nftgenerator.domain.entity.NftCollection;
import org.mapstruct.*;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = {NftAssetMapper.class, NftResourceMapper.class})
public interface NftCollectionMapper {

    @Named("toDto")
    @Mapping(target = "nftResourceDtoList", source = "nftResourceList", qualifiedByName = "toSortedDto")
    NftPrintableCollectionDto toDto(NftCollection entity);
}
