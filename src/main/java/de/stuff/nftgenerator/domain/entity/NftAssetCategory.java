package de.stuff.nftgenerator.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Objects;

import static java.util.Objects.isNull;
import static org.apache.commons.lang3.ObjectUtils.isNotEmpty;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@ToString(of = {"name", "layerPriority"})
@Jacksonized
@SuperBuilder
@Getter
@Setter
@Entity
@Table(schema = "nft", name = "asset_categories")
@SequenceGenerator(name = "base_entity_seq", sequenceName = "asset_category_id_seq", schema = "nft", allocationSize = 1)
public class NftAssetCategory extends BaseEntity {

    @NotBlank
    @Column(name = "name")
    private String name;

    @NotBlank
    @Column(name = "folder_path")
    private String folderPath;

    @NotNull
    @Column(name = "layer_priority")
    private Integer layerPriority;

    @Builder.Default
    @Column(name = "weight_on_skin", columnDefinition = "integer default 0")
    private Integer weightOnSkin = 0;

    @Builder.Default
    @Column(name = "is_valuable", columnDefinition = "boolean default true")
    private Boolean isValuable = true;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "collection_id")
    private NftCollection relatedCollection;

    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "category", cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    private List<NftAsset> nftAssetList;

    @Column(name = "total_asset_uniqueness_weight")
    private Integer totalAssetUniquenessWeight;

    @Column(name = "asset_usable_count_max")
    private Double maxAssetUsableCount;

    @Column(name = "asset_usable_count_average")
    private Double averageAssetUsableCount;

    @Column(name = "asset_usable_count_min")
    private Double minAssetUsableCount;

    @Column(name = "math_expected_value")
    private Double mathExpectedValue;

    @Column(name = "math_dispersion")
    private Double mathDispersion;

    public Double getMaxAssetUsableCount() {
        if (isNull(maxAssetUsableCount)) {
            this.calculateAssetUsableCounts();
        }
        return maxAssetUsableCount;
    }

    public Double getAverageAssetUsableCount() {
        if (isNull(averageAssetUsableCount)) {
            this.calculateAssetUsableCounts();
        }
        return averageAssetUsableCount;
    }

    public Double getMinAssetUsableCount() {
        if (isNull(minAssetUsableCount)) {
            this.calculateAssetUsableCounts();
        }
        return minAssetUsableCount;
    }

    private void calculateAssetUsableCounts() {
        if (isNotEmpty(nftAssetList)) {
            DoubleSummaryStatistics statistics = nftAssetList.parallelStream()
                    .map(NftAsset::getResourceUsableCount).filter(Objects::nonNull).mapToDouble(d -> d).summaryStatistics();
            double maxCount = statistics.getMax();
            double averageCount = statistics.getAverage();
            double minCount = statistics.getMin();
            maxAssetUsableCount = maxCount != 0.0 ? maxCount : null;
            minAssetUsableCount = minCount != 0.0 ? minCount : null;
            averageAssetUsableCount = averageCount != 0.0 ? averageCount : null;
        }
    }
}
