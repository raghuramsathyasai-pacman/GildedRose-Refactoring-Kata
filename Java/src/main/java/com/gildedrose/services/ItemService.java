package com.gildedrose.services;

public interface ItemService {
    void updateQuality();
    void updateSellIn();
    Integer getCurrentQuality();
    Integer getCurrentSellIn();
    boolean resetQualityIfRequired();
    Integer getMaxQuality();
}
