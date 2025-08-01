package de.stuff.nftgenerator.service.utils;

import de.stuff.nftgenerator.domain.entity.NftResource;

import java.util.Comparator;

public class NftResourcesIndexComparator implements Comparator<NftResource> {

    public int compare(NftResource a1, NftResource a2) {
        if (a1.getIndex().equals(a2.getIndex())) {
            return 0;
        }
        if (a1.getIndex() > a2.getIndex()) {
            return 1;
        } else {
            return -1;
        }
    }
}
