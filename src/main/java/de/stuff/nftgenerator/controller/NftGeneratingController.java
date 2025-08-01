package de.stuff.nftgenerator.controller;

import de.stuff.nftgenerator.domain.dto.NftMetaplexConfigDto;
import de.stuff.nftgenerator.domain.entity.NftCollection;
import de.stuff.nftgenerator.service.MediaGenerator;
import de.stuff.nftgenerator.service.NftCollectionLoader;
import de.stuff.nftgenerator.service.NftCollectionStatisticService;
import de.stuff.nftgenerator.service.implementation.ImageRenderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.awt.*;
import java.io.IOException;

import static java.util.Objects.isNull;


@Transactional
@Slf4j
@RestController
@RequestMapping(path = NftGeneratingController.BASE_PATH)
@RequiredArgsConstructor
@Api(value = "NFT Generating Management Controller")
public class NftGeneratingController {

    public static final String BASE_PATH = "/api/staff";
    public static final String PATH_LOAD_COLLECTION_METADATA = "/load_collection";
    public static final String PATH_GENERATE_RESOURCES = "/generate";
    public static final String PATH_CALCULATE_RARITY = "/calculate";
    public static final String PATH_NORMALIZE_RARITY = "/normalize";
    public static final String PATH_RENDER_RESOURCES = "/render";
    public static final String PATH_UPLOAD_METAPLEX_RESOURCE_DATA = "/upload_chain_data";

    private final NftCollectionLoader nftCollectionLoader;
    private final MediaGenerator imageDropchichiGenerator;
    private final MediaGenerator imageTripleMonkeyGenerator;
    private final NftCollectionStatisticService rarityCalculator;
    private final ImageRenderService imageRenderService;

    @ApiOperation("Load collection metadata")
    @GetMapping(path = PATH_LOAD_COLLECTION_METADATA)
    public ResponseEntity<String> loadCollectionMetadata(@RequestParam(value = "collection_name") String collectionName,
                                                         @RequestParam(value = "reload", defaultValue = "false", required = false) Boolean reload) {
        long startLoadTime = System.nanoTime();

        //load collection from json file with metadata
        NftCollection collection = nftCollectionLoader.loadNftCollectionDataFromJson(collectionName, reload);
        log.info("! collection '{}' ", collection);
        log.info("! collection imported by '{}' sec ", (System.nanoTime() - startLoadTime) / 1000000000.0);
        if (isNull(collection)) {
            throw new RuntimeException("Collection is null. Check metadata collection name");
        }
        return new ResponseEntity<>("success", HttpStatus.OK);
    }

    @ApiOperation("Generate Resources for Collection")
    @GetMapping(path = PATH_GENERATE_RESOURCES)
    public ResponseEntity<String> generateResources(@RequestParam(value = "collection_name") @NotBlank String collectionName) {
        long startLoadTime = System.nanoTime();
        // generate media (image) resource
        MediaGenerator mediaGenerator = !collectionName.equals("Dropchichi") ? imageTripleMonkeyGenerator : imageDropchichiGenerator;
        NftCollection collection = mediaGenerator.generateResourceCollection(collectionName);
        log.info("! collection was generated and saved by '{}' sec ", (System.nanoTime() - startLoadTime) / 1000000000.0);
        log.info("! resourceList.size '{}' ", collection.getGeneratedAssetsJoinNameSet().size());
        return new ResponseEntity<>("success", HttpStatus.OK);
    }

    @ApiOperation("Calculate rarity for Collection")
    @GetMapping(path = PATH_CALCULATE_RARITY)
    public ResponseEntity<String> calculateRarity(@RequestParam(value = "collection_name") String collectionName) {
        long startLoadTime = System.nanoTime();
        // generate media (image) resource
        NftCollection collection = rarityCalculator.calculateRarity(collectionName);
        log.info("! collection rarity was calculated and saved by '{}' sec ", (System.nanoTime() - startLoadTime) / 1000000000.0);
        log.info("! resourceList.size '{}' ", collection.getGeneratedAssetsJoinNameSet().size());
        return new ResponseEntity<>("success", HttpStatus.OK);
    }

    @ApiOperation("Normalize rarity for Collection")
    @GetMapping(path = PATH_NORMALIZE_RARITY)
    public ResponseEntity<String> normalizeRarity(@RequestParam(value = "collection_name") String collectionName) {
        long startLoadTime = System.nanoTime();
        // generate media (image) resource
        NftCollection collection = rarityCalculator.normalizeRarity(collectionName);
        log.info("! collection rarity was normalized and saved by '{}' sec ", (System.nanoTime() - startLoadTime) / 1000000000.0);
        log.info("! resourceList.size '{}' ", collection.getGeneratedAssetsJoinNameSet().size());
        return new ResponseEntity<>("success", HttpStatus.OK);
    }

    @ApiOperation("Render Resources for Collection")
    @GetMapping(path = PATH_RENDER_RESOURCES)
    public ResponseEntity<String> renderResources(@RequestParam(value = "collection_name") @NotBlank String collectionName) {
        EventQueue.invokeLater(() -> {
            try {
                imageRenderService.setVisible(true);
                imageRenderService.initializeRender(collectionName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        return new ResponseEntity<>("rendering successfully started", HttpStatus.OK);
    }

    @ApiOperation("Upload resource chain data for our collection")
    @PostMapping(path = PATH_UPLOAD_METAPLEX_RESOURCE_DATA)
    public ResponseEntity<String> uploadMetaplexData(@RequestParam(value = "collection_name") String collectionName,
                                                     @RequestParam(value = "metaplex_id") String metaplexId,
                                                     @RequestBody @Valid NftMetaplexConfigDto metaplexConfig) {

        nftCollectionLoader.updateCollectionFromBlockChain(collectionName, metaplexId, metaplexConfig);
        log.info("! metaplex data for collection '{}' was loaded for metaplexId '{}' and resourceSize '{}' ",
                collectionName, metaplexId, metaplexConfig.getResourceList().size());
        return new ResponseEntity<>("success", HttpStatus.OK);
    }
}
