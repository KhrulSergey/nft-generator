package de.stuff.nftgenerator.mapper;


import de.stuff.nftgenerator.domain.dto.*;
import de.stuff.nftgenerator.domain.dto.*;
import de.stuff.nftgenerator.domain.entity.NftAsset;
import de.stuff.nftgenerator.domain.entity.NftCollection;
import de.stuff.nftgenerator.domain.entity.NftResource;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class NftMetaplexMapper {

    @Named("toDto")
    @Mapping(target = "sellerRoyaltyInHundredPercentage", source = "entity.relatedCollection.holderInfo.sellerRoyaltyInHundredPercentage")
    @Mapping(target = "fileNameWithoutExtension", source = "index")
    @Mapping(target = "imageUrl", source = "entity.fileName")
    @Mapping(target = "externalUrl", source = "entity.officialNftURL")
    @Mapping(target = "assetList", source = "entity.assetList", qualifiedByName = "toAssetDtoList")
    @Mapping(target = "relatedCollection", source = "entity.relatedCollection", qualifiedByName = "toDto")
    @Mapping(target = "resourceProperty", source = "entity", qualifiedByName = "propsFromEntity")
    public abstract NftMetaplexResourceDto toDto(NftResource entity);

    @IterableMapping(qualifiedByName = "toDto")
    public abstract List<NftMetaplexResourceDto> toDto(List<NftResource> entities);

    @Named("toDto")
    @Mapping(target = "assetCategoryName", source = "entity.category.name")
    @Mapping(target = "assetName", source = "entity.name")
    @Mapping(target = "assetListSizeInCategory", expression = "java(entity.getCategory().getNftAssetList().size())")
    public abstract NftMetaplexAssetDto toDto(NftAsset entity);

    @IterableMapping(qualifiedByName = "toDto")
    @Named("toAssetDtoList")
    public abstract List<NftMetaplexAssetDto> toAssetDtoList(List<NftAsset> entity);

    @Named("toDto")
    public abstract NftMetaplexCollectionInfoDto toDto(NftCollection entity);

    @Named("propsFromEntity")
    @Mapping(target = "resourceFiles", source = "entity", qualifiedByName = "toFileInfoFto")
    @Mapping(target = "resourceCategory", source = "entity.type.categoryType")
    @Mapping(target = "resourceCreators", source = "entity.relatedCollection.holderInfo.nftCreators")
    public abstract NftMetaplexResourcePropertiesDto propsFromEntity(NftResource entity);

    @Named("toFileInfoFto")
    public List<NftMetaplexResourceFileInfoDto> toFileInfoFto(NftResource entity) {
        return List.of(NftMetaplexResourceFileInfoDto.builder()
                .resourceFileUri(entity.getFileName())
                .resourceType(entity.getType())
                .build());
    }
}
