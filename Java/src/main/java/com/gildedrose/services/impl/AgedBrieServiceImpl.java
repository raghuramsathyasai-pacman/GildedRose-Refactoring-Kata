package com.gildedrose.services.impl;

import com.gildedrose.Item;
import com.gildedrose.services.ItemService;

public class AgedBrieServiceImpl implements ItemService {
    Integer maxQuality = 50;
    Item item;
    public AgedBrieServiceImpl(Item item) {
        this.item = item;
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
    public void updateQuality() {
        if (resetQualityIfRequired())
            return;
        if (this.item.quality < this.maxQuality) {
            this.item.quality++;
        }
        updateSellIn();
    }

    @Override
    public boolean resetQualityIfRequired() {
        if (this.item.quality >= this.maxQuality) {
            this.item.quality = this.maxQuality;
            updateSellIn();
            return true;
        }
        return false;
    }

    @Override
    public Integer getMaxQuality() {
        return this.maxQuality;
    }

    @Override
    public Integer getCurrentSellIn() {
        return this.item.sellIn;
    }
}
