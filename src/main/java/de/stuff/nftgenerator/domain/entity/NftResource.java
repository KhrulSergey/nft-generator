package de.stuff.nftgenerator.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import de.stuff.nftgenerator.domain.dto.NftMetaplexResourceFileInfoDto;
import de.stuff.nftgenerator.domain.enums.NftResourceType;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@ToString(callSuper = true, of = {"name", "rankTotal", "rarityScoreTotal", "assetList"})
@SuperBuilder
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(schema = "nft", name = "resources")
@SequenceGenerator(name = "base_entity_seq", sequenceName = "resource_id_seq", schema = "nft", allocationSize = 1)
public class NftResource extends BaseEntity {

    @NotBlank
    @Column(name = "name")
    private String name;

    @Column(name = "name_unique")
    private String uniqueName;

    @NotNull
    @Column(name = "index")
    private Integer index;

    @NotBlank
    @Column(name = "guid", unique = true)
    private String guid;

    @Column(name = "chain_metadata_link")
    private String chainMetadataLink;

    @Column(name = "chain_image_link")
    private String chainImageLink;

    @Type(type = "jsonb")
    @Column(name = "chain_files_link_list", columnDefinition = "jsonb")
    private List<NftMetaplexResourceFileInfoDto> chainFilesLinkList;

    @JsonProperty("onChain")
    private Boolean chainActiveStatus;

    @Column(name = "file_name")
    private String fileName;

    @Column(name = "file_path")
    private String filePath;

    @NotNull
    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private NftResourceType type;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    //calculated total rarity of all parts/assets
    @Column(name = "rank_common")
    private Integer rankCommon;

    @Column(name = "rank_artistical")
    private Integer rankArtistical;

    @Column(name = "rank_total")
    private Integer rankTotal;

    @Column(name = "rarity_score_common")
    private Double rarityScoreCommon;

    @Column(name = "rarity_score_artistical")
    private Double rarityScoreArtistical;

    @Column(name = "rarity_score_trait_counting")
    private Double rarityScoreTraitCounting;

    @Column(name = "rarity_score_total")
    private Double rarityScoreTotal;

    @EqualsAndHashCode.Exclude
    @JsonIgnore
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collection_id", nullable = false)
    private NftCollection relatedCollection;

    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @ManyToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinTable(schema = "nft", name = "resource_assets",
            joinColumns = @JoinColumn(name = "resource_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "asset_id", referencedColumnName = "id"))
    private List<NftAsset> assetList;

    @Column(name = "count_non_default_asset")
    private Long countNonDefaultAsset;

    @Type(type = "jsonb")
    @Column(name = "skin_types_composition_map", columnDefinition = "jsonb")
    private Map<String, Double> skinTypeCompositionMap;

    @Type(type = "jsonb")
    @Column(name = "colors_composition_map", columnDefinition = "jsonb")
    private Map<String, Double> colorsCompositionMap;

    public String getOfficialNftURL() {
        return relatedCollection.getHolderInfo().getOfficialNftURL() + this.guid;
    }
}
