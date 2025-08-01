package de.stuff.nftgenerator.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@ToString(of = {"name"})
@Data
@Entity
@Table(schema = "nft", name = "skin_types")
@SequenceGenerator(name = "base_entity_seq", sequenceName = "skin_type_id_seq", schema = "nft", allocationSize = 1)
public class NftSkinType extends BaseEntity {

    @Column(name = "name")
    private String name;

    @JsonIgnore
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collection_id", nullable = false)
    private NftCollection relatedCollection;
}
