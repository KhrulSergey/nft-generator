package de.stuff.nftgenerator.service.implementation;

import de.stuff.nftgenerator.domain.dto.NftCollectionPropDto;
import de.stuff.nftgenerator.domain.dto.NftPrintableCollectionDto;
import de.stuff.nftgenerator.domain.dto.NftResourceDto;
import de.stuff.nftgenerator.service.utils.NftAssetLayerComparator;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static de.stuff.nftgenerator.service.utils.Preferences.SCREEN_HEIGHT;
import static java.util.Objects.isNull;

@Slf4j
public abstract class ImagePrinterService extends JPanel {

    protected final NftCollectionPropDto properties;
    protected final NftPrintableCollectionDto collection;
    protected final int collectionSize;
    private final List<Finished> finishedListeners;
    private boolean started;

    protected ImagePrinterService(NftPrintableCollectionDto collection) {
        this.collection = collection;
        if (isNull(collection) || isNull(collection.getCollectionPropDto())) {
            throw new IllegalArgumentException("!> NftCollection was NULL in ImagePrinter");
        }
        this.properties = collection.getCollectionPropDto();
        this.collectionSize = collection.getNftResourceDtoList().size();
        finishedListeners = new ArrayList<>();
        started = false;

        if (goalImageHeight() > SCREEN_HEIGHT) {
            super.setSize((int) (goalImageWidth() * ((double) SCREEN_HEIGHT) / goalImageHeight()), SCREEN_HEIGHT);
        } else {
            super.setSize((int) this.goalImageWidth(), (int) this.goalImageHeight());
        }
    }

    public void start() {
        started = true;
        super.repaint();
    }

    protected boolean started() {
        return started;
    }

    protected abstract void draw(Graphics2D g);

    protected abstract double goalImageWidth();

    protected abstract double goalImageHeight();

    protected abstract String getImageOutputFileName();

    /**
     * Draw image on JFrame
     */
    @Override
    public void paint(Graphics g) {
        super.paint(g);

        if (!started) {
            return;
        }

        var bImg = new BufferedImage((int) this.goalImageWidth(), (int) this.goalImageHeight(), BufferedImage.TYPE_INT_ARGB);
        var cg = bImg.createGraphics();

        this.draw(cg);

        var screenImg = this.scale(bImg, ((double) getHeight()) / this.goalImageHeight());
        g.drawImage(screenImg, 0, 0, this);

        try {
            ImageIO.write(bImg, properties.getOutputResourceExtension(), createImageOutputFile());
        } catch (IOException e) {
            throw new Error(e);
        }
    }

    /**
     * Create new File for resource
     */
    protected File createImageOutputFile() {
        return new File(this.getImageOutputFilePath());
    }

    /**
     * Compose output resource file full path from collection props and resource settings
     */
    protected String getImageOutputFilePath() {
        return collection.getOutputCollectionPath() + this.getImageOutputFileName();
    }

    protected void drawResource(NftResourceDto nftResource, Graphics2D g, int x, int y) {
        this.drawResource(nftResource, g, x, y, null);
    }

    /**
     * Render nftResource from list of asset image with specified or calculated scale (by collection goal size and current asset size)
     * (MAIN COMPOSE IMAGE METHOD)
     *
     * @param nftResource entry to be rendered
     * @param scaleRate   specified scale value, if null then it'll be calculated
     */
    protected void drawResource(NftResourceDto nftResource, Graphics2D g, int x, int y, Double scaleRate) {
        nftResource.getAssetList().stream().sorted(new NftAssetLayerComparator()).forEach(asset -> {
            try {
                Image image = asset.getImageFile();
                Double currentScaleRate = scaleRate;
                if (isNull(currentScaleRate)) {
                    double widthScale = this.goalImageWidth() / image.getWidth(null); // goalWidth / currentImageWidth
                    double heightScale = this.goalImageHeight() / image.getHeight(null); // goalHeight / currentImageHeight
                    currentScaleRate = Math.max(widthScale, heightScale);
                }
                g.drawImage(this.scale(image, currentScaleRate), x, y, null);
                    } catch (IOException e) {
                        log.error("!> error while loading image file for asset '{}'. Check data!", asset.getName());
                    }
                }
        );

    }

    /**
     * Scale Image dimension to specified scaleRate
     */
    protected Image scale(Image image, double scaleRate) {
        if (scaleRate == 1.0) {
            return image;
        }
        var width = (int) (image.getWidth(null) * scaleRate);
        var height = (int) (image.getHeight(null) * scaleRate);
        return image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
    }

    public void addFinishedListener(Finished finished) {
        finishedListeners.add(finished);
    }

    protected void finish() {
        for (var finished : finishedListeners) {
            finished.onFinish();
        }
    }

    public interface Finished {
        void onFinish();
    }
}
