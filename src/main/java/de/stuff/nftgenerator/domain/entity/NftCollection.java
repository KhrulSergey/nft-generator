package de.stuff.nftgenerator.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import de.stuff.nftgenerator.domain.dto.NftCollectionPropDto;
import de.stuff.nftgenerator.domain.dto.NftHolderInfoDto;
import de.stuff.nftgenerator.domain.enums.NftResourceCategoryType;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import javax.persistence.*;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@ToString(callSuper = true, of = {"name", "type"})
@SuperBuilder
@Getter
@Setter
@Entity
@TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
@Table(schema = "nft", name = "collections")
@SequenceGenerator(name = "base_entity_seq", sequenceName = "collection_id_seq", schema = "nft", allocationSize = 1)
public class NftCollection extends BaseEntity {

    @NotBlank
    @Column(name = "name", unique = true)
    private String name;

    @Column(name = "metaplex_id", unique = true)
    private String metaplexId;

    @Column(name = "metaplex_config_uuid", unique = true)
    private String metaplexConfigUUID;

    @NotBlank
    @Column(name = "family_name")
    private String familyName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @JsonProperty("collectionType")
    @NotNull
    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private NftResourceCategoryType type;

    @Valid
    @NotNull
    @Type(type = "jsonb")
    @Column(name = "collection_props", columnDefinition = "jsonb")
    private NftCollectionPropDto collectionPropDto;

    @Valid
    @NotNull
    @Type(type = "jsonb")
    @Column(name = "holder_info", columnDefinition = "jsonb")
    private NftHolderInfoDto holderInfo;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "relatedCollection", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<NftAssetCategory> assetCategoryList;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "relatedCollection", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<NftUniquenessCategory> uniquenessCategoryList;

    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "relatedCollection", cascade = CascadeType.MERGE, fetch = FetchType.LAZY)
    private List<NftAsset> nftAssetList;

    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "relatedCollection", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<NftSkinType> nftSkinTypeList;

    @JsonIgnore
    @Type(type = "jsonb")
    @Column(name = "generated_assets_join_name", columnDefinition = "jsonb")
    private Set<String> generatedAssetsJoinNameSet;

    @JsonIgnore
    @Type(type = "jsonb")
    @Column(name = "generated_resources_name", columnDefinition = "jsonb")
    private Set<String> generatedResourcesNameSet;

    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "relatedCollection", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<NftResource> nftResourceList;

    @Column(name = "max_possible_resource_count")
    private Long maxPossibleResourceCount;

    @JsonIgnore
    @Type(type = "jsonb")
    @Column(name = "asset_count_resource_count_map", columnDefinition = "jsonb")
    private Map<Long, Long> assetCountResourceCountMap;

    public String getOutputCollectionPath() {
        return collectionPropDto.getOutputResourcePath() + File.separator + this.getName();
    }
}
