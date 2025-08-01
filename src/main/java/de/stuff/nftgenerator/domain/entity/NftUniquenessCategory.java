package de.stuff.nftgenerator.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * frequency of use specific asset in generation NFT in 'chance' score (max 100)
 */

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@ToString(of = {"name", "value"})
@Jacksonized
@SuperBuilder
@Getter
@Setter
@Entity
@Table(schema = "nft", name = "uniqueness_categories")
@SequenceGenerator(name = "base_entity_seq", sequenceName = "uniqueness_category_id_seq", schema = "nft", allocationSize = 1)
public class NftUniquenessCategory extends BaseEntity {

    @NotBlank
    @Column(name = "name")
    private String name;

    @NotNull
    @Column(name = "value")
    private Integer value;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "collection_id")
    private NftCollection relatedCollection;
}
