package de.stuff.nftgenerator.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class NftMetaplexResourceDto {

    private String name;

    @JsonIgnore
    private String fileNameWithoutExtension;

    private String symbol = "";

    // Human readable description of the asset.
    private String description;

    // royalties percentage awarded to creators	-> shown as a percentage received by each co-creator
    @JsonProperty("seller_fee_basis_points")
    private Integer sellerRoyaltyInHundredPercentage;

    //todo update_authority
    // public key of the metadata -> string -> owner shown in the single NFT view, can be updated in the send NFT modal
    //todo primary_sale_happened -> boolean	 -> flag describing whether the primary sale of the token happened visible in the send NFT modal, can be updated

    // Link to arweave image storage "https://www.arweave.net/abcd5678?ext=png",
    //URL to the image of the asset. PNG, GIF and JPG file formats are supported. You may use the ?ext={file_extension}
    // query to provide information on the file type.
    @JsonProperty("image")
    private String imageUrl;

    // Link to arweave media storage "https://www.arweave.net/abcd5678?ext=png",
    //URL to a multi-media attachment of the asset. The supported file formats are MP4 and MOV for video, MP3, FLAC and
    //WAV for audio and GLB for AR/3D assets. You may use the ?ext={file_extension} query to provide information on the file type.
    @JsonProperty("animation_url")
    private String animationUrl;

    // Link to external resource (image or official site)
    // URL to an external application or website where users can also view the asset.
    @JsonProperty("external_url")
    private String externalUrl;

    @JsonProperty("attributes")
    private List<NftMetaplexAssetDto> assetList;

    @JsonProperty("collection")
    private NftMetaplexCollectionInfoDto relatedCollection;

    @JsonProperty("properties")
    private NftMetaplexResourcePropertiesDto resourceProperty;

}
