package de.stuff.nftgenerator.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.awt.*;
import java.io.Serializable;

@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class NftCollectionPropDto implements Serializable {

    private static final long serialVersionUID = -8266523375729858903L;

    @NotBlank
    private String assetsPath;
    @NotBlank
    private String assetExtension;

    @NotNull
    private Integer collectionSizeLimit;

    @Builder.Default
    private boolean useAllAssetsWithGenerating = false;

    @NotBlank
    private String outputResourceBaseName;

    @NotNull
    private Dimension outputResourceDimension;

    @NotBlank
    private String outputResourceExtension;

    @NotBlank
    private String outputResourcePath;
}
