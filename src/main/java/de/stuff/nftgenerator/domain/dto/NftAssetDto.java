package de.stuff.nftgenerator.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.File;
import java.io.IOException;

@Data
public class NftAssetDto {

    private Long id;

    private String fileName;

    private String name;

    private String category;

    private Integer categoryLayerPriority;

    private String color;

    private String skinType;

    private String skinColor;

    private String skinPairName;

    private String feature;

    private String relatedCollection;

    private Boolean isDefault = false;

    //frequency of use specific asset in generation NFT in percentage
    private String uniqueness;

    private Integer resourceUsableCount;

    private Double rarityCommon;

    private Double rarityArtistical;

    private Double rarityScoreCommon;

    private Double rarityScoreWeighted;

    private String filePath;

    @JsonIgnore
    public Image getImageFile() throws IOException {
//        if (image == null) {
//            image = ImageIO.read(new File(this.filePath));
//        }
        return ImageIO.read(new File(this.filePath));
    }
}
