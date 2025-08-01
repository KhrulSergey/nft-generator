package de.stuff.nftgenerator.controller;

import de.stuff.nftgenerator.config.swagger.ApiPageable;
import de.stuff.nftgenerator.domain.dto.NftAssetCategoryDto;
import de.stuff.nftgenerator.domain.dto.NftCollectionFilters;
import de.stuff.nftgenerator.domain.dto.NftResourceDto;
import de.stuff.nftgenerator.domain.entity.NftCollection;
import de.stuff.nftgenerator.mapper.NftAssetCategoryMapper;
import de.stuff.nftgenerator.mapper.NftResourceMapper;
import de.stuff.nftgenerator.service.NftCollectionStatisticService;
import de.stuff.nftgenerator.service.NftEntityManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@Slf4j
@RestController
@RequestMapping(path = NftCollectionController.BASE_PATH)
@RequiredArgsConstructor
@Api(value = "NFT Collection Controller")
public class NftCollectionController {

    public static final String BASE_PATH = "/api/collection";
    public static final String PATH_GET_COLLECTION = "/";
    public static final String PATH_GET_COLLECTION_FILTERS = "/filters";
    public static final String PATH_GET_RESOURCES = "/resources";

    private final NftEntityManager nftEntityManager;
    private final NftAssetCategoryMapper assetCategoryMapper;
    private final NftResourceMapper resourceMapper;
    private final NftCollectionStatisticService rarityCalculator;

    @ApiOperation("Get collection")
    @GetMapping(path = PATH_GET_COLLECTION)
    public ResponseEntity<NftCollection> getCollection(@RequestParam(value = "collection_name") String collectionName) {
        return new ResponseEntity<>(nftEntityManager.getCollection(collectionName), HttpStatus.OK);
    }

    @ApiOperation("Get resource filters by collection")
    @GetMapping(path = PATH_GET_COLLECTION_FILTERS)
    public ResponseEntity<NftCollectionFilters> getFilters(@RequestParam(value = "collection_name") String collectionName) {
        NftCollection collection = nftEntityManager.getCollection(collectionName);
        List<NftAssetCategoryDto> categoryDtoList = assetCategoryMapper.toDto(collection.getAssetCategoryList());
        NftCollectionFilters nftCollectionFilters = new NftCollectionFilters(categoryDtoList,
                collection.getAssetCountResourceCountMap());
        return new ResponseEntity<>(nftCollectionFilters, HttpStatus.OK);
    }

    @ApiPageable
    @ApiOperation("Get resources for Collection")
    @GetMapping(path = PATH_GET_RESOURCES)
    public ResponseEntity<Page<NftResourceDto>> getResources(@PageableDefault Pageable pageable,
                                                             @RequestParam(value = "collection_name") String collectionName,
                                                             @RequestParam(value = "asset_id_list", required = false) List<Long> assetIdList,
                                                             @RequestParam(value = "asset_count", required = false) Long assetCount) {
        return new ResponseEntity<>(nftEntityManager.getResources(pageable, collectionName, assetIdList, assetCount)
                .map(resourceMapper::toDto), HttpStatus.OK);
    }
}
