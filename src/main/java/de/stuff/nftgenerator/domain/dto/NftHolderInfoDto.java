package de.stuff.nftgenerator.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

import static java.util.Objects.nonNull;

@Data
public class NftHolderInfoDto {
    // !!Check that sum of resourceCreator.shareRating = 100
    @NotNull
    @JsonProperty("creators")
    List<NftResourceCreatorDto> nftCreators;

    @NotNull
    //seller royalty for each NFT resource
    private Double sellerRoyaltyInPercentage;

    @NotBlank
    // official site url to NFT Collection
    private String officialNftURL;

    @JsonIgnore
    public int getSellerRoyaltyInHundredPercentage() {
        return nonNull(sellerRoyaltyInPercentage) ? (int) (sellerRoyaltyInPercentage * 100) : 0;
    }
}
