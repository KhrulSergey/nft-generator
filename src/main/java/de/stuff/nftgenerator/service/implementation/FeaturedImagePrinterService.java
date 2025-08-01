package de.stuff.nftgenerator.service.implementation;

import de.stuff.nftgenerator.domain.dto.NftPrintableCollectionDto;
import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.util.Collections;
import java.util.stream.Collectors;

import static de.stuff.nftgenerator.service.utils.Preferences.*;

@Slf4j
public class FeaturedImagePrinterService extends ImagePrinterService {

    public FeaturedImagePrinterService(NftPrintableCollectionDto collection) {
        super(collection);
    }

    @Override
    public void draw(Graphics2D g) {
        double tThumbWidth = this.goalImageWidth() / F_I_MAX_COL;
        double tThumbHeight = this.goalImageHeight() / F_I_MAX_ROW;

        double scaleRate = this.goalImageWidth() / (super.getWidth() * F_I_MAX_COL);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, (int) this.goalImageWidth(), (int) this.goalImageHeight());

        var collectables = collection.getNftResourceDtoList().parallelStream()
                .limit(F_I_MAX_COL * F_I_MAX_ROW).collect(Collectors.toList());
        Collections.shuffle(collectables);

        for (int i = 0, row = 0, col = 0; row < F_I_MAX_ROW; i++, col++) {
            var collectable = collectables.get(i % collectables.size());

            log.debug("Draw: drawing @ ('{}'/'{}', '{}'/'{}')", col, F_I_MAX_COL, row, F_I_MAX_ROW);
            log.debug("Draw: drawing @ ( width '{}', height '{}', scale rate '{}')", tThumbWidth, tThumbHeight, scaleRate);

            drawResource(collectable, g, (int) (col * tThumbWidth), (int) (row * tThumbHeight), scaleRate);

            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2));
            g.drawRect((int) (col * tThumbWidth), (int) (row * tThumbHeight), (int) tThumbWidth, (int) tThumbHeight);

            if (col >= F_I_MAX_COL - 1) {
                row++;
                col = -1;
            }
        }
    }

    @Override
    protected double goalImageWidth() {
        return F_I_PIXELS_W;
    }

    @Override
    protected double goalImageHeight() {
        return F_I_PIXELS_H;
    }

    @Override
    protected String getImageOutputFileName() {
        return collection.getName() + "_feature_image" + "." + collection.getCollectionPropDto().getOutputResourceExtension();
    }

    @Override
    public void paint(Graphics g) {
        if (!createImageOutputFile().exists()) {
            super.paint(g);
        }

        if (started()) {
            finish();
        }
    }
}
