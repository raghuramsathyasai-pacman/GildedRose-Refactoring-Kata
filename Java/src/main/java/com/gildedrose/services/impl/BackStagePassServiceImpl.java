package com.gildedrose.services.impl;

import com.gildedrose.Item;
import com.gildedrose.services.ItemService;

import java.util.*;
import java.util.stream.Stream;

public class BackStagePassServiceImpl implements ItemService {
    Integer maxQuality = 50;
    Item item;
    Comparator<Map.Entry<Integer, Integer>> comparator = Comparator.comparingInt(Map.Entry::getKey);
    List<Map.Entry<Integer, Integer>> qualitySellInMap = Stream.of(
        Map.entry(0, 0),
        Map.entry(10, 2),
        Map.entry(5, 3),
        Map.entry(Integer.MAX_VALUE, 1)
    ).sorted(comparator).toList();

    Integer[] keys = qualitySellInMap.stream()
        .map(Map.Entry::getKey)
        .toArray(Integer[]::new);

    public BackStagePassServiceImpl(Item item) {
        this.item = item;
    }

    @Override
    public void updateQuality() {
        if (resetQualityIfRequired())
            return;
        Integer qualityDropIn = getQualityDropIn(this.item.sellIn);
        if (qualityDropIn != null) {
            this.item.quality += qualityDropIn;
        }
        updateSellIn();
    }

    Integer getQualityDropIn(Integer sellIn) {
        for (int i = keys.length-1; i > 0; i--) {
            if (sellIn <= keys[i] && sellIn > keys[i-1]) {
                return qualitySellInMap.get(i).getValue();
            }
        }
        return null;
    }

    @Override
    public boolean resetQualityIfRequired() {
        if (this.item.sellIn<=0) {
            this.item.quality = 0;
            updateSellIn();
            return true;
        } else {
            if (this.item.quality>=this.maxQuality) {
                this.item.quality = this.maxQuality;
                updateSellIn();
                return true;
            }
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
