package com.gildedrose.services.impl;

import com.gildedrose.Item;
import com.gildedrose.services.ItemService;

public class SulfurasServiceImpl implements ItemService {
    Integer maxQuality = 80;
    Item item;
    public SulfurasServiceImpl(Item item) {
        this.item = item;
    }

    @Override
    public void updateQuality() {
        if (resetQualityIfRequired())
            return;
        this.item.quality = this.maxQuality;
        updateSellIn();
    }

    @Override
    public void updateSellIn() {
        this.item.sellIn--;
    }

    @Override
    public Integer getCurrentQuality() {
        return this.item.quality;
    }

    @Override
    public boolean resetQualityIfRequired() {
        this.item.quality = this.maxQuality;
        updateSellIn();
        return true;
    }

    @Override
    public Integer getCurrentSellIn() {
        return this.item.sellIn;
    }

    @Override
    public Integer getMaxQuality() {
        return this.maxQuality;
    }
}
