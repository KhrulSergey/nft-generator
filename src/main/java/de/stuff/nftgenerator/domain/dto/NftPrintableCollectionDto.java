package de.stuff.nftgenerator.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.File;
import java.util.List;

@Data
public class NftPrintableCollectionDto {

    private String name;

    private NftCollectionPropDto collectionPropDto;

    @JsonIgnore
    private List<NftResourceDto> nftResourceDtoList;

    @JsonIgnore
    public String getOutputCollectionPath() {
        return collectionPropDto.getOutputResourcePath() + File.separator + this.getName();
    }
}
