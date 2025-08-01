package de.stuff.nftgenerator.service.implementation;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.stuff.nftgenerator.domain.dto.NftCollectionPropDto;
import de.stuff.nftgenerator.domain.dto.NftMetaplexResourceDto;
import de.stuff.nftgenerator.domain.dto.NftPrintableCollectionDto;
import de.stuff.nftgenerator.domain.entity.NftCollection;
import de.stuff.nftgenerator.mapper.NftCollectionMapper;
import de.stuff.nftgenerator.mapper.NftMetaplexMapper;
import de.stuff.nftgenerator.service.NftEntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.isNull;
import static org.apache.commons.lang3.ObjectUtils.isEmpty;

@Slf4j
@RequiredArgsConstructor
@Transactional
@Service
public class ImageRenderService extends JFrame implements ImagePrinterService.Finished {

    private final NftEntityManager nftEntityManager;
    private final NftMetaplexMapper metaplexMapper;
    private final NftCollectionMapper nftCollectionMapper;
    private final ObjectMapper jacksonMapper;

    private final List<ImagePrinterService> imagePrinters = new ArrayList<>();
    private int printerIndex;

    public void initializeRender(String collectionName) throws IOException {
        NftCollection collection = nftEntityManager.getCollection(collectionName);
        if (isNull(collection)) {
            throw new RuntimeException(String.format("Collection %s was not found", collectionName));
        }
        this.setTitle("Generate collection '" + collection.getName() + "'");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        NftCollectionPropDto collectionPropDto = collection.getCollectionPropDto();

        log.debug("^ try to create folder for output collection of nft resource media files for collection '{}'", collection.getName());
        var output = new File(collectionPropDto.getOutputResourcePath() + File.separator + collection.getName());
        if (!output.exists()) {
            output.mkdirs();
        }

        log.debug("^ try to save metaplex metadata of nft resources for collection '{}'", collection.getName());

        this.saveNftResourceMetadataJsonList(collection);

        NftPrintableCollectionDto printableCollection = nftCollectionMapper.toDto(collection);

        log.debug("^ try to render nft resource media files for collection '{}'", collection.getName());
        var nftImagePrinter = new NftImagePrinterService(printableCollection);
        nftImagePrinter.addFinishedListener(this);
        this.imagePrinters.add(nftImagePrinter);

//        todo is image map of resources needed?
//        var featuredImagePrinter = new FeaturedImagePrinter(new PrintOptions(output), collection);
//        featuredImagePrinter.addFinishedListener(this);
//        printers.add(featuredImagePrinter);
        this.printNext();
    }

    private void saveNftResourceMetadataJsonList(NftCollection collection) {
        List<NftMetaplexResourceDto> metaplexResourceDtoList = metaplexMapper.toDto(collection.getNftResourceList());
        if (isEmpty(metaplexResourceDtoList)) {
            log.error("!> error while converting NftResource to metaplex metadata for collection '{}'", collection.getName());
            return;
        }
        String outputResourcePath = collection.getOutputCollectionPath() + File.separator;
        try {
            for (NftMetaplexResourceDto resource : metaplexResourceDtoList) {
                // Writing data to a file
                jacksonMapper.writeValue(new File(outputResourcePath + resource.getFileNameWithoutExtension() + ".json"), resource);
            }
        } catch (IOException e) {
            log.error("!> error while saving metaplex metadata to a json file for collection '{}'", collection.getName(), e);
            e.printStackTrace();
            throw new RuntimeException("error while saving metaplex metadata to a json file for collection" + collection.getName());
        }
    }

    public void printNext() {
        var printer = this.imagePrinters.get(this.printerIndex);
        super.setSize(printer.getWidth(), printer.getHeight() + 20);
        super.add(printer);
        printer.start();
    }

    @Override
    public void onFinish() {
        remove(this.imagePrinters.get(this.printerIndex));
        printerIndex++;

        if (this.printerIndex >= this.imagePrinters.size()) {
            this.setVisible(false);
            this.dispose();  //Destroy the JFrame object
            return;
        }
        this.printNext();
    }
}
