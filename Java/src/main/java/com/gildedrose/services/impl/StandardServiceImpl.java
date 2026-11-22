package com.gildedrose.services.impl;

import com.gildedrose.Item;
import com.gildedrose.services.ItemService;


public class StandardServiceImpl implements ItemService {
    Integer maxQuality = 50;
    Integer defaultDropInQuality = 1;
    Item item;
    public StandardServiceImpl(Item item) {
        this.item = item;
    }

    @Override
    public void updateQuality() {
        if (resetQualityIfRequired())
            return;
        int dropInQuality = this.item.sellIn <= 0 ? this.defaultDropInQuality*2 : this.defaultDropInQuality;
        this.item.quality = Math.max(0, this.item.quality-dropInQuality);
        updateSellIn();
    }

    @Override
    public boolean resetQualityIfRequired() {
        if (this.item.quality<=0) {
            this.item.quality = 0;
            updateSellIn();
            return true;
        }
        return false;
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
    public Integer getCurrentSellIn() {
        return this.item.sellIn;
    }

    @Override
    public Integer getMaxQuality() {
        return this.maxQuality;
    }
}
