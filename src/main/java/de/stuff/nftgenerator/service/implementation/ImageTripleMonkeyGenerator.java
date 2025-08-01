package de.stuff.nftgenerator.service.implementation;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.stuff.nftgenerator.domain.dto.NftCollectionPropDto;
import de.stuff.nftgenerator.domain.entity.NftAsset;
import de.stuff.nftgenerator.domain.entity.NftAssetCategory;
import de.stuff.nftgenerator.domain.entity.NftCollection;
import de.stuff.nftgenerator.domain.entity.NftResource;
import de.stuff.nftgenerator.domain.enums.NftResourceType;
import de.stuff.nftgenerator.service.MediaGenerator;
import de.stuff.nftgenerator.service.NftEntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.InputStream;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static de.stuff.nftgenerator.service.utils.NftGeneratorFilter.filterTripleMonkeyAssetList;
import static de.stuff.nftgenerator.service.utils.NftGeneratorFilter.filterValuableAssetForTripleMonkey;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.BooleanUtils.isTrue;
import static org.apache.commons.lang3.ObjectUtils.isEmpty;
import static org.apache.commons.lang3.ObjectUtils.isNotEmpty;
import static org.apache.commons.lang3.StringUtils.*;
import static org.apache.commons.text.WordUtils.capitalize;
import static org.apache.commons.text.WordUtils.uncapitalize;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service("imageTripleMonkeyGenerator")
public class ImageTripleMonkeyGenerator implements MediaGenerator {

    private final NftEntityManager nftEntityManager;
    private final ObjectMapper jacksonMapper;

    private final Random rand = new Random();

    private final String adjectivesFilePath = "adjectives.json";
    private List<String> uniqueAdjectiveList;
    private int currentGeneratedResourcesIndex = 0;

    @Override
    public NftCollection generateResourceCollection(String collectionName) {
        NftCollection collection = nftEntityManager.getCollection(collectionName);
        if (isNull(collection)) {
            throw new RuntimeException("Collection with collectionName: " + collectionName + " is null. Load metadata first");
        }
        if (isNotEmpty(collection.getNftResourceList())) {
            log.debug("^ collection resources is not empty. Reject to generate NFT resources (images) for collection: '{}'. " +
                    "Return this collection", collection.getName());
            return collection;
        }
        log.debug("^ try to generate resources with asset composition for collection: '{}'", collection.getName());

        try {
            InputStream importFileStream = new ClassPathResource(adjectivesFilePath).getInputStream();
            Set<String> uniqueAdjectiveSet = jacksonMapper.readValue(importFileStream, new TypeReference<Set<String>>() {
            });
            uniqueAdjectiveList = new ArrayList<>(uniqueAdjectiveSet);
        } catch (Exception e) {
            log.error("!> couldn't load and parse json adjectives list", e);
        }

        this.generateFirstResourcePopulation(collection);
        log.debug("^ try to save generated resources.size '{}' for collection: '{}'",
                collection.getNftResourceList().size(), collection.getName());
        collection = nftEntityManager.saveCollection(collection);

        //update collection data from DB with relation
        if (collection.getCollectionPropDto().isUseAllAssetsWithGenerating()) {
            collection = this.checkAndCompleteResourceCollectionGeneration(collectionName);
        } else {
            log.debug("^ collection is not required to use all assets in generation process.");
        }

        log.debug("^ finish generated process with resources.size '{}' for collection: '{}'",
                collection.getNftResourceList().size(), collection.getName());
        return collection;
    }

    private NftCollection generateFirstResourcePopulation(NftCollection collection) {
        log.debug("^ try to generate first image population for collection: '{}'", collection.getName());
        List<NftAssetCategory> assetCategoryList = collection.getAssetCategoryList().parallelStream()
                .map(this::calculateTotalAssetUniquenessWeight).collect(Collectors.toList());
        // get/calculate generate limit
        long generationLimit = this.getGenerationLimit(collection);
        log.debug("^ try to generate '{}' images for collection: '{}'", generationLimit, collection.getName());
        // compose nft resource data and assets
        List<NftResource> nftResources = new ArrayList<>();
        Set<String> generatedAssetsJoinNameSet = new HashSet<>();

        for (int i = 0; i < generationLimit; i++) {
            List<NftAsset> resourceAssetList;
            String resourceAssetListHash;
            int index = 0;
            do {
                if (index > generationLimit) {
                    log.warn("~ can't generate more unique resources with current 'color' rules. Stop generating with '{}' resources", i);
                    resourceAssetList = null;
                    break;
                }
                resourceAssetList = this.generateResourceAssetList(assetCategoryList);
                if (isEmpty(resourceAssetList)) {
                    log.warn("~ can't generate more unique resources with current 'color' rules. Stop generating with '{}' resources", i);
                    resourceAssetList = null;
                    break;
                }

                boolean isFaceMask = resourceAssetList.parallelStream()
                        .anyMatch(a -> containsIgnoreCase(a.getFileName(), "mask"));
                boolean shirtFullCoverage = resourceAssetList.parallelStream()
                        .anyMatch(a -> containsIgnoreCase(a.getFeature(), "full-coverage"));
                //filter assets from list that doesn't matter on uniqueness of resource
                resourceAssetListHash = resourceAssetList.parallelStream()
                        .filter(filterValuableAssetForTripleMonkey(isFaceMask, shirtFullCoverage)).map(NftAsset::getName)
                        .collect(Collectors.joining("+"));
                index++;
            } while (!generatedAssetsJoinNameSet.add(resourceAssetListHash));
            if (isEmpty(resourceAssetList)) {
                log.warn("~ stop generating first image population for collection: '{}' with '{}' resources", collection.getName(), i);
                break;
            }
            NftResource resource = this.composeNftResource(collection, resourceAssetList);
            nftResources.add(resource);
        }

        Map<Long, Long> assetCountResourceCountMap = nftResources.parallelStream()
                .collect(Collectors.groupingBy(NftResource::getCountNonDefaultAsset, Collectors.counting()));

        collection.setAssetCountResourceCountMap(assetCountResourceCountMap);
        collection.setGeneratedAssetsJoinNameSet(generatedAssetsJoinNameSet);
        collection.setNftResourceList(nftResources);
        return collection;
    }

    private NftCollection checkAndCompleteResourceCollectionGeneration(String collectionName) {
        NftCollection collection = nftEntityManager.getCollection(collectionName);
        if (isNull(collection) || isEmpty(collection.getNftResourceList())) {
            log.warn("^ collection resources is  empty. Reject to checkAndCompleteResourceCollectionGeneration for NFT resources (images) for collection: '{}'. " +
                    "Return this collection", collection.getName());
            return collection;
        }

        log.debug("^ collection required to use all assets in generation process. try to continue to generate resources");

        List<NftAsset> unusedAssetList = new ArrayList<>();
        List<NftAsset> assetList = collection.getNftAssetList();
        for (NftAsset asset : assetList) {
            if (isEmpty(asset.getResourceList())) {
                unusedAssetList.add(asset);
            }
        }
        if (isEmpty(unusedAssetList)) {
            log.warn("^ collection generated properly, there is no unused asset. Returning current collection");
            return collection;
        }
        log.debug("^ collection needs to use assets '{}' in generation process. try to generate new resources", unusedAssetList);
        List<NftResource> nftResources = collection.getNftResourceList();
        List<NftAssetCategory> assetCategoryList = collection.getAssetCategoryList();
        Set<String> generatedAssetsJoinNameSet = collection.getGeneratedAssetsJoinNameSet();
        for (NftAsset unusedAsset : unusedAssetList) {
            List<NftAsset> resourceAssetList = null;
            String resourceAssetListHash;
            int index = 0;
            do {
                if (index > unusedAssetList.size()) {
                    log.warn("~ can't generate more unique resources for unused assets with current 'color' rules. " +
                            "Stop generating with '{}' resources", nftResources.size());
                    break;
                }
                resourceAssetList = this.generateResourceAssetList(assetCategoryList);
                if (isNull(resourceAssetList)) {
                    log.warn("~ can't generate more unique resources with current 'color' rules for unusedAsset '{}'. " +
                            "Continue generating resources for other unusedAssetList", unusedAsset.getName());
                    break;
                }
                resourceAssetList.removeIf(a -> nonNull(a.getCategory()) && a.getCategory().equals(unusedAsset.getCategory()));
                resourceAssetList.add(unusedAsset);

                boolean isFaceMask = resourceAssetList.parallelStream()
                        .anyMatch(a -> containsIgnoreCase(a.getFileName(), "mask"));
                boolean shirtFullCoverage = resourceAssetList.parallelStream()
                        .anyMatch(a -> containsIgnoreCase(a.getFeature(), "full-coverage"));

                resourceAssetListHash = resourceAssetList.parallelStream()
                        .filter(filterValuableAssetForTripleMonkey(isFaceMask, shirtFullCoverage)).map(NftAsset::getName)
                        .collect(Collectors.joining("+"));
                index++;
            } while (!generatedAssetsJoinNameSet.add(resourceAssetListHash));

            if (isEmpty(resourceAssetList)) {
                log.warn("~ continue generating resources for other unusedAssetList for collection: '{}'", collection.getName());
                continue;
            }
            nftResources.add(this.composeNftResource(collection, resourceAssetList));
        }
        collection.setGeneratedAssetsJoinNameSet(generatedAssetsJoinNameSet);
        collection.setNftResourceList(nftResources);
        return nftEntityManager.saveCollection(collection);
    }

    private NftResource composeNftResource(NftCollection collection, List<NftAsset> resourceAssetList) {
        NftCollectionPropDto collectionPropDto = collection.getCollectionPropDto();

        Map<String, Double> skinTypeCompositionMap = resourceAssetList.parallelStream()
                .filter(asset -> isNotBlank(asset.getSkinTypeName()))
                .collect(Collectors.groupingBy(NftAsset::getSkinTypeName, Collectors.summingDouble(NftAsset::getCategoryWeightOnSkin)))
                .entrySet().parallelStream().filter(e -> e.getValue() > 0.0)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
//                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
//                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (oldValue, newValue) -> oldValue, LinkedHashMap::new));

        double totalSkinTypeComposition = skinTypeCompositionMap.values().parallelStream().reduce(0.0, Double::sum);

        if (totalSkinTypeComposition > 0 && totalSkinTypeComposition != 100.0) {
//            throw new RuntimeException("skinTypeCompositionMap sum is not 100");
        }

        Map<String, Double> colorsCompositionMap = resourceAssetList.parallelStream().filter(asset -> isNotBlank(asset.getColor()))
                .collect(Collectors.groupingBy(NftAsset::getColor, Collectors.summingDouble(NftAsset::getCategoryWeightOnSkin)))
                .entrySet().parallelStream().filter(e -> e.getValue() > 0.0)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
//                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
//                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (oldValue, newValue) -> oldValue, LinkedHashMap::new));

        double totalColorsComposition = colorsCompositionMap.values().parallelStream().reduce(0.0, Double::sum);

        if (totalColorsComposition > 0 && totalColorsComposition != 100.0) {
            throw new RuntimeException("colorsCompositionMap sum is not 100");
        }

        //TODO do description from colorsCompositionMap and skinTypeCompositionMap
        //Fixme
        String description = "";

        String fileName = currentGeneratedResourcesIndex + "." + collectionPropDto.getOutputResourceExtension();
        String fullPath = collection.getOutputCollectionPath() + File.separator + fileName;
        int currentIndex = currentGeneratedResourcesIndex++;
        return NftResource.builder()
                .name(String.format("%s #%d", collectionPropDto.getOutputResourceBaseName(), currentIndex))
                .uniqueName(this.generateNftResourceName(collectionPropDto))
                .index(currentIndex)
                .guid(UUID.randomUUID().toString())
                .skinTypeCompositionMap(skinTypeCompositionMap)
                .colorsCompositionMap(colorsCompositionMap)
                .type(NftResourceType.getByFormatName(collectionPropDto.getOutputResourceExtension()))
                .fileName(fileName)
                .filePath(fullPath)
                .assetList(resourceAssetList)
                .countNonDefaultAsset(resourceAssetList.parallelStream().filter(Predicate.not(NftAsset::getIsDefault)).count())
                .relatedCollection(collection)
                .build();
    }

    private String generateNftResourceName(NftCollectionPropDto collectionPropDto) {
        if (isEmpty(uniqueAdjectiveList)) {
            return null;
        }
        String adjective = uniqueAdjectiveList.remove(rand.nextInt(uniqueAdjectiveList.size() - 1));
        return capitalize(adjective) + " " + uncapitalize(collectionPropDto.getOutputResourceBaseName());
    }

    private NavigableMap<Integer, NftAsset> composeNftAssetMapWithRarityWeight(List<NftAsset> assetList) {
        if (isNull(assetList)) {
            throw new RuntimeException("Error in composeNftAssetMapWithRarityWeight. " +
                    "Couldn't load List<NftAsset> for generateResourceCollection in ImageGeneratorImpl");
        }
        int totalWeight = 0;
        NavigableMap<Integer, NftAsset> assetMap = new TreeMap<>();
        for (NftAsset asset : assetList) {
            Integer rarity = asset.getUniqueness().getValue();
            if (isNull(rarity)) {
                log.error("!> rarity for asset '{}' is NULL. Check data", asset.getId());
                continue;
            }
            totalWeight += rarity;
            assetMap.put(totalWeight, asset);
        }
        return assetMap;
    }

    private long getGenerationLimit(NftCollection collection) {
        long possibleAssetCombinationCount = this.calculateTotalCombinationCount(collection);
        collection.setMaxPossibleResourceCount(possibleAssetCombinationCount);
        long generationLimit = collection.getCollectionPropDto().getCollectionSizeLimit().longValue();
        if (generationLimit > possibleAssetCombinationCount) {
            log.warn("~ collection resource goal size was reduced from '{} 'to possible combination count '{}'" +
                            " according to asset list size '{}'", generationLimit, possibleAssetCombinationCount,
                    nftEntityManager.getAssetListSizeByCollection(collection));
            generationLimit = possibleAssetCombinationCount;
        }
        return generationLimit;
    }

    private List<NftAsset> generateResourceAssetList(List<NftAssetCategory> assetCategoryList) {
        List<NftAsset> assetList;

        String skinColor;
        Boolean isFaceMask = null;
        String headSkinName = null;
        String eyesSkinPairName = null;
        String hatSkinPairName = null;
        int outerIndex = 0;
        do {
            // break attempt repeating if we try to find compatible asset with suitable skinColor 2 times more than
            // a list of asset in current category,
            if (outerIndex > assetCategoryList.size() * 2) {
                log.warn("~ break repeating attempts to find compatible assets because of attempt limit");
                return null;
            }
            skinColor = null;
            assetList = new ArrayList<>();
            for (NftAssetCategory category : assetCategoryList) {
                String categoryName = category.getName();
                if (isTrue(isFaceMask)) {
                    if (categoryName.contains("eye") || categoryName.contains("Nose")
                            || categoryName.contains("Mouth") || categoryName.contains("Head deco")) {
                        continue;
                    }
                }
                NftAsset nftAsset;

                // define pair for already known skinPairName in Eyes and Hat category
                if (isNotBlank(eyesSkinPairName) && categoryName.contains("eye")) {
                    String finalEyesSkinPairName = eyesSkinPairName;
                    nftAsset = category.getNftAssetList().parallelStream()
                            .filter(a -> a.getSkinPairName().equals(finalEyesSkinPairName)).findFirst()
                            .orElseThrow(() -> {
                                throw new RuntimeException("!> Error in generating process. Can't find pair for " +
                                        finalEyesSkinPairName + " skinPairName");
                            });
                    assetList.add(nftAsset);
                    //exit from for cycle - we already find proper asset to add in list
                    continue;
                }
                if (isNotBlank(hatSkinPairName) && categoryName.contains("Head deco")) {
                    String finalHeadDecoSkinPairName = hatSkinPairName;
                    nftAsset = category.getNftAssetList().parallelStream()
                            .filter(a -> a.getSkinPairName().equals(finalHeadDecoSkinPairName)).findFirst()
                            .orElseThrow(() -> {
                                throw new RuntimeException("!> Error in generating process. Can't find pair for " +
                                        finalHeadDecoSkinPairName + " skinPairName");
                            });
                    assetList.add(nftAsset);
                    //exit from for cycle - we already find proper asset to add in list
                    continue;
                }

                // prepare asset list from category for weighted generation
                NavigableMap<Integer, NftAsset> assetMap = this.composeNftAssetMapWithRarityWeight(
                        category.getNftAssetList().parallelStream().filter(filterTripleMonkeyAssetList(skinColor,
                                headSkinName, eyesSkinPairName))
                                .collect(Collectors.toList()));

                int totalWeight = assetMap.lastKey();
                int rndAssetWeightIndex = rand.nextInt(totalWeight);
                nftAsset = this.getNftAssetFromRarityMap(rndAssetWeightIndex, assetMap);
                if (categoryName.equals("Face")) {
                    isFaceMask = containsIgnoreCase(nftAsset.getFileName(), "mask");
                    headSkinName = nftAsset.getSkinTypeName();
                }
                if (isBlank(skinColor) && isNotBlank(nftAsset.getSkinColor())) {
                    skinColor = nftAsset.getSkinColor();
                }

                //define skin pair name for Eyes and Hat asset
                if (isBlank(eyesSkinPairName) && categoryName.contains("eye")) {
                    if (isBlank(nftAsset.getSkinPairName())) {
                        throw new RuntimeException("!> Error in generating process. EyesSkinPairName is NULL for asset " + nftAsset.getName());
                    }
                    eyesSkinPairName = nftAsset.getSkinPairName();
                }
                if (isBlank(hatSkinPairName) && categoryName.contains("Head deco")) {
                    if (isBlank(nftAsset.getSkinPairName())) {
                        throw new RuntimeException("!> Error in generating process. Head deco skinPairName is NULL for asset " + nftAsset.getName());
                    }
                    hatSkinPairName = nftAsset.getSkinPairName();
                }

                assetList.add(nftAsset);
            }
            outerIndex++;
        } while (isEmpty(assetList));
        return assetList;
    }

    private long calculateTotalCombinationCount(NftCollection collection) {
        List<NftAssetCategory> assetCategoryList = collection.getAssetCategoryList();
        return assetCategoryList.stream().mapToLong(nftEntityManager::getAssetListSizeByCategory)
                .reduce(1L, (a, b) -> a * b);
    }

    private NftAssetCategory calculateTotalAssetUniquenessWeight(NftAssetCategory category) {
        //choose one of variants according PC performance
//        int totalAssetUniquenessWeight = category.getNftAssetList().stream()
//                .mapToInt(a -> a.getUniqueness().getValue()).sum();
        int totalAssetUniquenessWeight = nftEntityManager.getTotalAssetUniquenessWeightByCategory(category.getId());
        category.setTotalAssetUniquenessWeight(totalAssetUniquenessWeight);
        return category;
    }

    private NftAsset getNftAssetFromRarityMap(int keyToSearch, NavigableMap<Integer, NftAsset> assetMap) {
        Integer before = assetMap.floorKey(keyToSearch);
        Integer after = assetMap.ceilingKey(keyToSearch);
        if (after == null) {
            return assetMap.get(before);
        }
        return assetMap.get(after);
    }
}
