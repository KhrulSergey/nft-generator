package de.stuff.nftgenerator.mapper;

import de.stuff.nftgenerator.domain.dto.NftResourceDto;
import de.stuff.nftgenerator.domain.entity.NftResource;
import de.stuff.nftgenerator.service.utils.NftResourcesIndexComparator;
import org.mapstruct.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Transactional
@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = {NftAssetMapper.class})
public abstract class NftResourceMapper {

    @Named("toDto")
    @Mapping(target = "relatedCollection", source = "entity.relatedCollection.name")
    public abstract NftResourceDto toDto(NftResource entity);

    @IterableMapping(qualifiedByName = "toDto")
    public abstract List<NftResourceDto> toDto(List<NftResource> list);

    @Named("toSortedDto")
    public List<NftResourceDto> toSortedDto(List<NftResource> list) {
        return list.parallelStream()
                .sorted(new NftResourcesIndexComparator())
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
