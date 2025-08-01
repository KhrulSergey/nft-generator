package de.stuff.nftgenerator.service.implementation;

import de.stuff.nftgenerator.domain.dto.NftPrintableCollectionDto;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import static de.stuff.nftgenerator.service.utils.Preferences.RENDER_PER_MINUTE;

@Slf4j
public class NftImagePrinterService extends ImagePrinterService {

    private final Timer repaintTimer;
    private int index = 0;

    public NftImagePrinterService(NftPrintableCollectionDto collection) {
        super(collection);
        repaintTimer = new Timer(60 * 1000 / RENDER_PER_MINUTE, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                log.debug("^ try to print nft resource with index '{}' on collection '{}'", index, collection.getName());

                while (createImageOutputFile().exists()) {
                    index++;
                }

                if (index < collectionSize) {
                    repaint();
                } else {
                    log.warn("~ stop printing nft resource with index '{}' on collection.size '{}'", index, collectionSize);
                    repaintTimer.stop();
                    finish();
                }
            }
        });
    }

    @Override
    public void start() {
        super.start();
        repaintTimer.start();
    }

    /**
     * Evoke drawing procedure for current resource with indexNum = this.index
     */
    @Override
    public void draw(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, super.getWidth(), super.getHeight());
        this.drawResource(collection.getNftResourceDtoList().get(this.index), g, 0, 0);
    }

    @Override
    protected double goalImageWidth() {
        return collection.getCollectionPropDto().getOutputResourceDimension().getWidth();
    }

    @Override
    protected double goalImageHeight() {
        return collection.getCollectionPropDto().getOutputResourceDimension().getHeight();
    }

    @Override
    protected String getImageOutputFileName() {
        return File.separator + index + "." + properties.getOutputResourceExtension();
    }
}
