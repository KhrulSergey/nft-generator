package de.stuff.nftgenerator.service.utils;

import de.stuff.nftgenerator.domain.entity.NftAsset;

import java.util.function.Predicate;

import static java.util.Objects.isNull;
import static org.apache.commons.lang3.BooleanUtils.isTrue;
import static org.apache.commons.lang3.StringUtils.*;

public class NftGeneratorFilter {
    public static Predicate<NftAsset> filterDropchihiAssetList(String skinColor, String headSkinTypeName) {
        return entry -> {
            Boolean result = null;
            String entrySkinColor = entry.getSkinColor();
            String categoryName = entry.getCategory().getName();
            String entrySkinType = entry.getSkinTypeName();

            switch (categoryName) {
                case "Body":
                    if (isBlank(skinColor)) {
                        result = true;
                    }
                    break;
                case "Head":
                    if (isNotBlank(skinColor)) {
                        if (skinColor.equals("alien")) {
                            result = entrySkinType.equals("Alien omicronian") || entrySkinType.equals("Alien amphibiosan");
                        } else if (skinColor.equals("dropchichi")) {
                            result = entrySkinType.equals("Dropchichi");
                        }
                    }
                    break;
                case "Legs":
                    if (isNotBlank(skinColor) && skinColor.equals("alien")) {
                        result = isNotBlank(entrySkinColor) && entrySkinColor.equals(skinColor);
                    }
                    break;
                case "Eyes":
                case "Mouth":
                    if (headSkinTypeName.equals("Halloween")) {
                        result = isNotBlank(entrySkinType) && entrySkinType.equals("Halloween");
                    } else if (headSkinTypeName.equals("Snowman")) {
                        result = isNotBlank(entrySkinType) && entrySkinType.equals("Snowman");
                    } else {
                        result = isBlank(entrySkinType) || !entrySkinType.equals("Snowman");
                    }
                    break;
                case "Shirt":
                    if (isNotBlank(skinColor) && skinColor.equals("alien")) {
                        result = isTrue(entry.getIsDefault());
                    }
                    break;
                case "Body deco":
                    if (headSkinTypeName.equals("Snowman")) {
                        result = !containsIgnoreCase(entry.getName(), "chain");
                    }
                    break;
                case "Head deco":
                    if (isNotBlank(headSkinTypeName)) {
                        switch (headSkinTypeName) {
                            case "Neanderthal":
                                result = isBlank(entrySkinType) || entrySkinType.equals("Neanderthal")
                                        || entrySkinType.equals("Pirate") || entrySkinType.equals("Viking");
                                break;
                            case "Halloween":
                            case "Snowman":
                                result = (isNotBlank(entrySkinType) && entrySkinType.equals("Snowman")) || entry.getIsDefault();
                                break;
                            case "Alien omicronian":
                                result = isBlank(entrySkinType) || (!entrySkinType.equals("Alien amphibiosan") && !entrySkinType.equals("Snowman"));
                                break;
                            case "Viking":
                            case "Dropchichi":
                                result = isBlank(entrySkinType) || (!entrySkinType.equals("Zombie") && !entrySkinType.equals("Snowman"));
                                break;
                        }
                    }
                    break;
            }
            /** Default Rule */
            if (isNull(result)) {
                result = isBlank(skinColor) || isBlank(entrySkinColor) || entrySkinColor.equals(skinColor);
            }
            return result;
        };
    }

    public static Predicate<NftAsset> filterTripleMonkeyAssetList(String skinColor, String headSkinTypeName,
                                                                  String eyesSkinPairName) {
        return entry -> {
            Boolean result = null;
            String entrySkinColor = entry.getSkinColor();
            String categoryName = entry.getCategory().getName();

            switch (categoryName) {
                case "Head deco front":
                case "Head deco back":
                    if (entry.getName().equals("Boxing helmet")) {
                        result = isNotBlank(headSkinTypeName) &&
                                (headSkinTypeName.equals("Macaque") || headSkinTypeName.equals("Neanderthal"));
                    }
                    if (eyesSkinPairName.equals("Three eyes")) {
                        result = entry.getIsDefault();//no hat for character with third eyes
                    }
                    break;
                case "Mouth": {
                    if (isNotBlank(entry.getSkinTypeName()) && entry.getSkinTypeName().equals("Macaque")) {
                        result = headSkinTypeName.equals("Macaque") || headSkinTypeName.equals("Neanderthal");
                    }
                }
            }

            /** Default Rule */
            if (isNull(result)) {
                result = isBlank(skinColor) || isBlank(entrySkinColor) || entrySkinColor.equals(skinColor);
            }
            return result;
        };
    }

    public static Predicate<NftAsset> filterValuableAssetForTripleMonkey(boolean isFaceMask, boolean shirtFeature) {
        return entry -> {
            Boolean result = null;
            String categoryName = entry.getCategory().getName();

            switch (categoryName) {
                case "Body":
                    // if we had mask on character and shirt fully close the body, than the color body doesn't matter
                    if (isFaceMask && shirtFeature) {
                        result = false;
                    }
                    break;
            }

            /** Default Rule */
            if (isNull(result)) {
                result = entry.getIsCategoryValuable();
            }
            return result;
        };
    }
}
