package de.stuff.nftgenerator.service.implementation;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.stuff.nftgenerator.domain.dto.NftAssetDto;
import de.stuff.nftgenerator.domain.dto.NftCollectionPropDto;
import de.stuff.nftgenerator.domain.dto.NftMetaplexConfigDto;
import de.stuff.nftgenerator.domain.dto.NftMetaplexResourceDto;
import de.stuff.nftgenerator.domain.entity.NftAsset;
import de.stuff.nftgenerator.domain.entity.NftCollection;
import de.stuff.nftgenerator.domain.entity.NftResource;
import de.stuff.nftgenerator.mapper.NftAssetMapper;
import de.stuff.nftgenerator.service.NftCollectionLoader;
import de.stuff.nftgenerator.service.NftEntityManager;
import de.stuff.nftgenerator.service.cloudclient.HttpRestClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static org.springframework.util.CollectionUtils.isEmpty;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service("nftCollectionLoader")
public class NftCollectionLoaderImpl implements NftCollectionLoader {

    public final NftAssetMapper nftAssetMapper;
    public final NftEntityManager nftEntityManager;
    private final HttpRestClient httpRestClient;
    private final ObjectMapper jacksonMapper;

    private final String collectionMetaDataFolderPath = "nftCollectionsMetadata";
    private final String collectionMetaDataPostfix = "_Collection.json";
    private final String assetsMetaDataPostfix = "_Assets.json";

    public NftCollection loadNftCollectionDataFromJson(String collectionMetaDataName, boolean reload) {
        NftCollection existedCollection = nftEntityManager.getCollection(collectionMetaDataName);
        if (!reload && nonNull(existedCollection)) {
            return existedCollection;
        } else if (reload && nonNull(existedCollection)) {
            nftEntityManager.removeCollection(existedCollection);
        }
        String path = collectionMetaDataFolderPath + File.separator + collectionMetaDataName + collectionMetaDataPostfix;

        NftCollection loadedCollection;
        try {
            InputStream importFileStream = new ClassPathResource(path).getInputStream();
            loadedCollection = jacksonMapper.readValue(importFileStream, NftCollection.class);
        } catch (Exception e) {
            log.error("!> couldn't found and parse json metadata for collection", e);
            return null;
        }
        if (isNull(loadedCollection)) {
            log.error("!> error in parsing file '{}' with loadNftCollectionDataFromJson. No data was received", path);
            throw new RuntimeException("Error in file:" + path + ". Couldn't load NftCollection FromJson with loadNftCollectionDataFromJson");
        }
        loadedCollection = nftEntityManager.saveCollection(loadedCollection);
        this.loadNftAssetsDataFromJson(collectionMetaDataName, loadedCollection);
        return loadedCollection;
    }

    @Override
    public void updateCollectionFromBlockChain(String collectionName, String metaplexId, NftMetaplexConfigDto metaplexConfig) {
        NftCollection collection = nftEntityManager.getCollection(collectionName);
        if (isNull(collection)) {
            throw new RuntimeException("Collection with specified name was not found");
        }
        collection.setMetaplexId(metaplexId);
        collection.setMetaplexConfigUUID(metaplexConfig.getProgramData().getConfigUUID());

        collection.getNftResourceList().parallelStream().forEach(r -> this.updateResourceMetadata(r, metaplexConfig));
        nftEntityManager.saveCollection(collection);
    }

    private NftResource updateResourceMetadata(NftResource resource, NftMetaplexConfigDto metaplexConfig) {
        NftMetaplexConfigDto.NftMetaplexResourceInfoDto metaplexInfo = metaplexConfig.getResourceList().get(resource.getIndex());
        if (isNull(metaplexInfo)) {
            log.error("!> error in metaplexConfig. There is not metaplex info for resource '{}' in config '{}'", resource.getName(), metaplexConfig);
            return resource;
            //FIXME uncomment
//            throw new RuntimeException("Resource" + resource.getName() + "data was not found in metaplex config");
        }
        resource.setChainMetadataLink(metaplexInfo.getResourceChainMetadataLink());
        resource.setChainActiveStatus(metaplexInfo.getResourceActiveStatus());
        NftMetaplexResourceDto metaplexResourceInfo = this.loadMetaplexResourceInfo(metaplexInfo.getResourceChainMetadataLink());
        resource.setChainImageLink(metaplexResourceInfo.getImageUrl());
        resource.setChainFilesLinkList(metaplexResourceInfo.getResourceProperty().getResourceFiles());
        return resource;
    }

    private NftMetaplexResourceDto loadMetaplexResourceInfo(String chainMetadataLink) {
        NftMetaplexResourceDto metaplexResourceInfo;
        String data = null;
        try {
            metaplexResourceInfo = jacksonMapper.readValue(new URL(chainMetadataLink), NftMetaplexResourceDto.class);
//            Response response = httpRestClient.getRequest(chainMetadataLink, null, null);
//            if (isNull(response) || isNull(response.body()) || !response.isSuccessful()) {
//                log.error("!> error while requesting arweave metadata info for link '{}'", chainMetadataLink);
//                //close response stream
//                Objects.requireNonNull(response.body()).close();
//                throw new RuntimeException("Some error while getting arweave metadata for " + chainMetadataLink);
//            }
//            data = response.body().string();
//            metaplexResourceInfo = jacksonMapper.readValue(data, NftMetaplexResourceDto.class);
        } catch (JsonParseException e) {
            log.error("!> error while parsing a metaplex resource info from chain storage by link '{}' with data '{}'", chainMetadataLink, data);
            throw new RuntimeException("Some error in Json data from chain storage by link " + chainMetadataLink);
        } catch (IOException e) {
            log.error("!> error IOException while requesting a metaplex resource info from chain storage by link '{}' with data '{}'", chainMetadataLink, data);
            throw new RuntimeException("Some IO error while getting a metaplex resource info from chain storage " + chainMetadataLink);
        }
        return metaplexResourceInfo;
    }

    private void loadNftAssetsDataFromJson(String collectionMetaDataName, NftCollection relatedCollection) {
        List<NftAssetDto> loadedAssetDtoList = null;
        String path = collectionMetaDataFolderPath + File.separator + collectionMetaDataName + assetsMetaDataPostfix;

        try {
            InputStream importFileStream = new ClassPathResource(path).getInputStream();
            loadedAssetDtoList = jacksonMapper.readValue(importFileStream, new TypeReference<List<NftAssetDto>>() {
            });
        } catch (Exception e) {
            log.error("!> couldn't found and parse json metadata assets for collection '{}'", collectionMetaDataName, e);
        }
        if (isEmpty(loadedAssetDtoList)) {
            log.error("!> error in parsing file '{}' with loadNftAssetsDataFromJson. No data was received", path);
            throw new RuntimeException("Error in file:" + path + ". Couldn't load NftAssets FromJson with loadNftAssetsDataFromJson");
        }
        List<NftAsset> assetList = nftAssetMapper.fromDto(loadedAssetDtoList);

        assetList = assetList.stream().map(a -> this.fillAssetProps(a, relatedCollection)).collect(Collectors.toList());
        assetList = nftEntityManager.saveAssetList(assetList);
        relatedCollection.setNftAssetList(assetList);
    }

    private NftAsset fillAssetProps(NftAsset asset, NftCollection relatedCollection) {
        asset.setRelatedCollection(relatedCollection);
        try {
            NftCollectionPropDto collectionPropDto = relatedCollection.getCollectionPropDto();
            String fullPath = collectionPropDto.getAssetsPath() + File.separator + asset.getCategory().getFolderPath()
                    + File.separator + asset.getFileName() + "." + collectionPropDto.getAssetExtension();
            asset.setFilePath(fullPath);
        } catch (Exception e) {
            log.error("dsdsd s");
        }
        return asset;
    }
}
