package de.stuff.nftgenerator.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import de.stuff.nftgenerator.service.utils.DeserializerNftCategoryJsonConverter;
import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.awt.*;
import java.util.List;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.ObjectUtils.isNotEmpty;

@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@ToString(of = {"fileName", "name", "category", "rarityScoreTotal", "rarityArtistical"})
@Data
@Entity
@Table(schema = "nft", name = "assets")
@SequenceGenerator(name = "base_entity_seq", sequenceName = "asset_id_seq", schema = "nft", allocationSize = 1)
public class NftAsset extends BaseEntity {

    @Column(name = "file_name")
    private String fileName;

    @NotNull
    @Column(name = "name", unique = true)
    private String name;

    @JsonDeserialize(contentConverter = DeserializerNftCategoryJsonConverter.class)
    @NotNull
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private NftAssetCategory category;

    @Transient
    private Integer categoryWeightOnSkin;

    @Transient
    private Boolean isCategoryValuable;

    @Column(name = "color")
    private String color;

    @ManyToOne
    @JoinColumn(name = "skin_type_id")
    private NftSkinType skinType;

    @Column(name = "color_skin")
    private String skinColor;

    @Column(name = "skin_pair")
    private String skinPairName;

    @Column(name = "feature")
    private String feature;

    @Transient
    private String skinTypeName;

    @JsonIgnore
    @NotNull
    @ManyToOne
    @JoinColumn(name = "collection_id", nullable = false)
    private NftCollection relatedCollection;

    @Builder.Default
    @Column(name = "is_default")
    private Boolean isDefault = false;

    //frequency of use specific asset in generation NFT in percentage
    @NotNull
    @ManyToOne
    @JoinColumn(name = "uniqueness_category_id", nullable = false)
    private NftUniquenessCategory uniqueness;

    @Column(name = "resource_usable_count")
    private Integer resourceUsableCount;

    @Column(name = "rarity_common")
    private Double rarityCommon;

    @Column(name = "rarity_artistical")
    private Double rarityArtistical;

    @Column(name = "rarity_score_common")
    private Double rarityScoreCommon;

    @Column(name = "rarity_score_artistical")
    private Double rarityScoreArtistical;

    @Column(name = "rarity_score_total")
    private Double rarityScoreTotal;

    @Column(name = "file_path")
    private String filePath;

    @JsonIgnore
    @Transient
    private Image image;

    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(schema = "nft", name = "resource_assets",
            joinColumns = @JoinColumn(name = "asset_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "resource_id", referencedColumnName = "id"))
    private List<NftResource> resourceList;

    public Integer getResourceUsableCount() {
        if (isNull(resourceUsableCount) && isNotEmpty(resourceList)) {
            resourceUsableCount = resourceList.size();
        }
        return resourceUsableCount;
    }

    public String getSkinTypeName() {
        if (nonNull(skinType)) {
            skinTypeName = skinType.getName();
        }
        return skinTypeName;
    }

    public Integer getCategoryWeightOnSkin() {
        if (isNull(categoryWeightOnSkin) && nonNull(category)) {
            categoryWeightOnSkin = category.getWeightOnSkin();
        }
        return categoryWeightOnSkin;
    }

    public Boolean getIsCategoryValuable() {
        if (isNull(isCategoryValuable) && nonNull(category)) {
            isCategoryValuable = category.getIsValuable();
        }
        return isCategoryValuable;
    }
}
