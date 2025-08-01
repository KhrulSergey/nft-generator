package de.stuff.nftgenerator.service.implementation;

import de.stuff.nftgenerator.domain.entity.NftAsset;
import de.stuff.nftgenerator.domain.entity.NftAssetCategory;
import de.stuff.nftgenerator.domain.entity.NftCollection;
import de.stuff.nftgenerator.domain.entity.NftResource;
import de.stuff.nftgenerator.service.NftCollectionStatisticService;
import de.stuff.nftgenerator.service.NftEntityManager;
import de.stuff.nftgenerator.service.utils.IntegerRankingCollector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.ObjectUtils.isEmpty;
import static org.apache.commons.lang3.ObjectUtils.isNotEmpty;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service
public class NftCollectionStatisticServiceImpl implements NftCollectionStatisticService {

    private final NftEntityManager nftEntityManager;

    private Map<Long, Double> assetCountMapRarity;

    private Double maxRarityScoreValue = 1000.0;

    @Override
    public NftCollection calculateRarity(String collectionName) {
        log.debug("^ try to calculate rarity for collection: '{}'", collectionName);
        NftCollection collection = nftEntityManager.getCollection(collectionName);
        this.calculateRarityValuesForCollection(collection);
        this.calculateResourcesRanks(collection);
        log.debug("^ try to save collection: '{}' with calculated rarities and ranks values", collectionName);
        return nftEntityManager.saveCollection(collection);
    }

    @Override
    public NftCollection calculateRarity(NftCollection collection) {
        log.debug("^ try to calculate rarity for collection: '{}'", collection.getName());
        this.calculateRarityValuesForCollection(collection);
        this.calculateResourcesRanks(collection);
        log.debug("^ try to save collection: '{}' with calculated rarities and ranks values", collection.getName());
        return nftEntityManager.saveCollection(collection);
    }

    @Override
    public NftCollection normalizeRarity(String collectionName) {
        log.debug("^ try to normalized rarities for collection: '{}'", collectionName);
        NftCollection collection = nftEntityManager.getCollection(collectionName);
        List<NftAsset> assetList = this.normalizeAssetRarityScoreList(collection.getNftAssetList());
        collection.setNftAssetList(assetList);

        List<NftResource> resourceList = this.normalizeResourceRarityScoreList(collection.getNftResourceList());
        collection.setNftResourceList(resourceList);

        log.debug("^ try to save collection: '{}' with normalized rarities and ranks values", collectionName);
        return nftEntityManager.saveCollection(collection);
    }

    private NftCollection calculateRarityValuesForCollection(NftCollection collection) {
        if (isNull(collection) || isEmpty(collection.getNftResourceList())) {
            log.debug("^ collection resources is  empty. Reject to recalculate rarity for NFT resources (images) for collection: '{}'. " +
                    "Return this collection", collection.getName());
            return collection;
        }
        log.debug("^ try to calculate asset and resource rarity for collection: '{}'", collection.getName());
        List<NftResource> resourceList = collection.getNftResourceList();
        double resourceSize = resourceList.size();

        List<NftAsset> assetList = collection.getNftAssetList().parallelStream()
                .filter(a -> isNotEmpty(a.getResourceList())).map(a -> this.calculateAssetRarity(a, resourceSize))
                .collect(Collectors.toList());
        this.normalizeAssetRarityScoreList(assetList);

        resourceList.parallelStream().forEach(this::calculateResourceRarity);
        this.normalizeResourceRarityScoreList(resourceList);

        log.debug("^ finish calculate rarity process for collection: '{}'", collection.getName());
        return collection;
    }

    private Map<Long, Double> calculateAssetCountMapRarity(NftCollection collection) {
        if (isNull(assetCountMapRarity)) {
            Map<Long, Long> assetCountResourceCountMap = collection.getAssetCountResourceCountMap();
            double resourceListSize = collection.getNftResourceList().size();
            assetCountMapRarity = assetCountResourceCountMap.entrySet().parallelStream()
                    .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue() / resourceListSize));
        }
        return assetCountMapRarity;
    }

    private NftCollection calculateResourcesRanks(NftCollection collection) {
        log.debug("^ try to calculate resources rank for collection: '{}'", collection.getName());
        List<NftResource> resourceList = collection.getNftResourceList();

        resourceList = resourceList.parallelStream()
                .sorted(Comparator.comparingDouble(NftResource::getRarityScoreCommon).reversed())
                .collect(new IntegerRankingCollector<>(
                        Comparator.comparingDouble(NftResource::getRarityScoreCommon),  // how to differentiate rankings
                        NftResource::getRankCommon,    // where to get rank for an element which was already ranked
                        (p, rank) -> {
                            p.setRankCommon(rank);
                            return p;
                        }    // how to create an element from another element values and a rank
                ));

        resourceList = resourceList.parallelStream()
                .sorted(Comparator.comparingDouble(NftResource::getRarityScoreArtistical).reversed())
                .collect(new IntegerRankingCollector<>(
                        Comparator.comparingDouble(NftResource::getRarityScoreArtistical),  // how to differentiate rankings
                        NftResource::getRankArtistical,    // where to get rank for an element which was already ranked
                        (p, rank) -> {
                            p.setRankArtistical(rank);
                            return p;
                        }    // how to create an element from another element values and a rank
                ));

        resourceList = resourceList.parallelStream()
                .sorted(Comparator.comparingDouble(NftResource::getRarityScoreTotal).reversed())
                .collect(new IntegerRankingCollector<>(
                        Comparator.comparingDouble(NftResource::getRarityScoreTotal),  // how to differentiate rankings
                        NftResource::getRankTotal,    // where to get rank for an element which was already ranked
                        (p, rank) -> {
                            p.setRankTotal(rank);
                            return p;
                        }    // how to create an element from another element values and a rank
                ));

        collection.setNftResourceList(resourceList);
        log.debug("^ finish calculate resources rank for collection: '{}'", collection.getName());
        return collection;
    }

    private NftAsset calculateAssetRarity(NftAsset nftAsset, double totalResourceSize) {
        NftAssetCategory assetCategory = nftAsset.getCategory();
        double nftUsableCount = nftAsset.getResourceUsableCount();
        double nftUniqueness = nftAsset.getUniqueness().getValue();

        double rarityArtistical = nftUniqueness / (double) assetCategory.getTotalAssetUniquenessWeight();
        nftAsset.setRarityArtistical(rarityArtistical);

        double rarityCommon = nftUsableCount / totalResourceSize;
        nftAsset.setRarityCommon(rarityCommon);

        double rarityScoreCommon = 1.0 / rarityCommon;
        nftAsset.setRarityScoreCommon(rarityScoreCommon);

        double rarityScoreArtistical = 1.0 / rarityArtistical;
        nftAsset.setRarityScoreArtistical(rarityScoreArtistical);

        this.calculateAssetScoreRarityTotal(nftAsset);
        return nftAsset;
    }

    private List<NftAsset> normalizeAssetRarityScoreList(List<NftAsset> assetList) {
        try {
            List<NftAsset> assetRankedList = assetList.parallelStream().filter(a -> nonNull(a.getRarityScoreCommon())).collect(Collectors.toList());
            double assetRarityCommonScoreMax = assetRankedList.parallelStream()
                    .mapToDouble(NftAsset::getRarityScoreCommon).max().orElse(0.0);
            double assetRarityArtisticalScoreMax = assetRankedList.parallelStream()
                    .mapToDouble(NftAsset::getRarityScoreArtistical).max().orElse(0.0);

            assetRankedList.parallelStream().forEach(a -> this.normalizeAssetRarityScore(a,
                    maxRarityScoreValue / assetRarityCommonScoreMax,
                    maxRarityScoreValue / assetRarityArtisticalScoreMax));

            assetRankedList.parallelStream().forEach(this::calculateAssetScoreRarityTotal);
            double assetRarityTotalScoreMax = assetRankedList.parallelStream()
                    .mapToDouble(NftAsset::getRarityScoreTotal).max().orElse(0.0);
            assetRankedList.parallelStream().forEach(a -> a.setRarityScoreTotal(a.getRarityScoreTotal() * maxRarityScoreValue / assetRarityTotalScoreMax));
            return assetList;
        } catch (Exception e) {
            throw new RuntimeException("Collection is not properly generated and calculated. Check data", e);
        }
    }

    private NftAsset normalizeAssetRarityScore(NftAsset nftAsset, double rarityCommonScoreWeight, double rarityArtisticalScoreWeight) {
        nftAsset.setRarityScoreCommon(nftAsset.getRarityScoreCommon() * rarityCommonScoreWeight);
        nftAsset.setRarityScoreArtistical(nftAsset.getRarityScoreArtistical() * rarityArtisticalScoreWeight);
        return nftAsset;
    }

    private NftAsset calculateAssetScoreRarityTotal(NftAsset nftAsset) {
        nftAsset.setRarityScoreTotal(nftAsset.getRarityScoreCommon() + nftAsset.getRarityScoreArtistical());
        return nftAsset;
    }

    private NftResource calculateResourceRarity(NftResource nftResource) {
        List<NftAsset> assetList = nftResource.getAssetList();
        double rarityScoreCommon = assetList.parallelStream()
                .mapToDouble(NftAsset::getRarityScoreCommon).sum();
        nftResource.setRarityScoreCommon(rarityScoreCommon);

        double rarityScoreArtistical = assetList.parallelStream()
                .mapToDouble(NftAsset::getRarityArtistical).sum();
        nftResource.setRarityScoreArtistical(rarityScoreArtistical);

        double rarityAssetCount = this.calculateAssetCountMapRarity(nftResource.getRelatedCollection())
                .get(nftResource.getCountNonDefaultAsset());
        double rarityScoreTraitCounting = 1 / rarityAssetCount;
        nftResource.setRarityScoreTraitCounting(rarityScoreTraitCounting);
        this.calculateResourceRarityTotal(nftResource);
        return nftResource;
    }

    private NftResource calculateResourceRarityTotal(NftResource nftResource) {
        nftResource.setRarityScoreTotal(nftResource.getRarityScoreCommon() * 0.4
                + nftResource.getRarityScoreArtistical() * 0.4
                + nftResource.getRarityScoreTraitCounting() * 0.2);
        return nftResource;
    }

    private List<NftResource> normalizeResourceRarityScoreList(List<NftResource> resourceList) {
        double resourceRarityCommonScoreMax = resourceList.parallelStream().mapToDouble(NftResource::getRarityScoreCommon).max().orElse(0.0);
        double resourceRarityArtisticalScoreMax = resourceList.parallelStream().mapToDouble(NftResource::getRarityScoreArtistical).max().orElse(0.0);
        double resourceRarityTraitCountingScoreMax = resourceList.parallelStream().mapToDouble(NftResource::getRarityScoreTraitCounting).max().orElse(0.0);
        resourceList.parallelStream().forEach(a -> this.normalizeResourceRarityScore(a,
                maxRarityScoreValue / resourceRarityCommonScoreMax,
                maxRarityScoreValue / resourceRarityArtisticalScoreMax,
                maxRarityScoreValue / resourceRarityTraitCountingScoreMax));

        resourceList.parallelStream().forEach(this::calculateResourceRarityTotal);
        double resourceRarityTotalScoreMax = resourceList.parallelStream().mapToDouble(NftResource::getRarityScoreTotal).max().orElse(0.0);
        resourceList.parallelStream().forEach(a -> a.setRarityScoreTotal(a.getRarityScoreTotal() * maxRarityScoreValue / resourceRarityTotalScoreMax));
        return resourceList;
    }

    private NftResource normalizeResourceRarityScore(NftResource nftResource, double rarityCommonScoreWeight,
                                                     double rarityArtisticalScoreWeight,
                                                     double rarityScoreTraitCountingWeight) {
        nftResource.setRarityScoreCommon(nftResource.getRarityScoreCommon() * rarityCommonScoreWeight);
        nftResource.setRarityScoreArtistical(nftResource.getRarityScoreArtistical() * rarityArtisticalScoreWeight);
        nftResource.setRarityScoreTraitCounting(nftResource.getRarityScoreTraitCounting() * rarityScoreTraitCountingWeight);
        return nftResource;
    }

    //todo delete until 01/01/22
//    private NftAsset calculateMathStatisticsInfo(NftAsset nftAsset) {
//        double zScaledRarity = (nftAsset.getRarityCommon() * 100.0 - nftAsset.getCategory().getMathExpectedValue())
//                / nftAsset.getCategory().getMathDispersion();
//
//        double zScaledRarity2 = (nftAsset.getRarityCommon() * 100.0 - nftAsset.getCategory().getAverageAssetUsableCount())
//                / nftAsset.getCategory().getMathDispersion();
//        nftAsset.setZScaledRarity(zScaledRarity);
//        return nftAsset;
//    }
//
//    private NftAssetCategory calculateMathStatisticsInfo(NftAssetCategory category) {
//        double mathExpectedValue = category.getNftAssetList().parallelStream().filter(a -> nonNull(a.getRarityCommon()))
//                .mapToDouble(a -> a.getRarityCommon() * 100.0 * a.getRarityArtistical()).sum();
//
//        double mathDispersion = category.getNftAssetList().parallelStream().filter(a -> nonNull(a.getRarityCommon()))
//                .mapToDouble(a -> a.getRarityArtistical() * Math.pow(a.getRarityCommon() * 100.0 - mathExpectedValue, 2)).sum();
//
//        DoubleSummaryStatistics mathDispersion2 = category.getNftAssetList().parallelStream().filter(a -> nonNull(a.getRarityCommon()))
//                .mapToDouble(a -> Math.pow(a.getRarityCommon() * 100.0 - mathExpectedValue, 2)).summaryStatistics();
//
//        category.setMathExpectedValue(mathExpectedValue);
//        category.setMathDispersion(mathDispersion);
//        return category;
//    }
}
