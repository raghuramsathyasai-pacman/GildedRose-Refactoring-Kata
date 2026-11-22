package com.gildedrose.services.impl;

import com.gildedrose.Item;
import com.gildedrose.factory.ItemToServiceFactory;
import com.gildedrose.services.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.gildedrose.TexttestFixture.ItemServiceTestsUtils.runServiceForParticularNumberOfDays;
import static org.junit.jupiter.api.Assertions.*;

class BackStagePassServiceImplTest {

    private static final String ITEM_NAME = "Backstage passes to a TAFKAL80ETC concert";
    private static final int INITIAL_SELL_IN = 12;
    private static final int INITIAL_QUALITY = 20;

    private Item item;
    private ItemService itemService;

    @BeforeEach
    void setUp() {
        ItemToServiceFactory.clearItemService();
    }

    @Test
    @DisplayName("Verify the increase in quality for a backstage pass is following the exact method of increase and becomes zero after sellIn date")
    void givenIHaveABackstagePass_whenIUpdateQuality_correctQualitIncrementMustBeDone() {
        item = ItemToServiceFactory.registerItem(ITEM_NAME, INITIAL_SELL_IN, INITIAL_QUALITY);
        itemService = ItemToServiceFactory.getItemService(item);
        assertEquals(BackStagePassServiceImpl.class, itemService.getClass());
        // run service for the first 2 days
        runServiceForParticularNumberOfDays(itemService,2);
        assertEquals(22, itemService.getCurrentQuality());
        assertEquals(10, itemService.getCurrentSellIn());
        // run service for next 5 days
        runServiceForParticularNumberOfDays(itemService, 5);
        assertEquals(5, itemService.getCurrentSellIn());
        assertEquals(32, itemService.getCurrentQuality());
        // run service for the next 5 days
        runServiceForParticularNumberOfDays(itemService,5);
        assertEquals(0, itemService.getCurrentSellIn());
        assertEquals(47, itemService.getCurrentQuality());
        // run service two more day
        runServiceForParticularNumberOfDays(itemService,2);
        assertEquals(-2, itemService.getCurrentSellIn());
        assertEquals(0, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("Verify if sell in date increases, quality does not increase beyond 50")
    void givenIHaveABackStagePass_whenIUpdateQuality_qualityNeverExceedsMaxQuality() {
        item = ItemToServiceFactory.registerItem(ITEM_NAME, 10, 40);
        itemService = ItemToServiceFactory.getItemService(item);
        runServiceForParticularNumberOfDays(itemService,5);
        assertEquals(5, itemService.getCurrentSellIn());
        assertEquals(50, itemService.getCurrentQuality());
        runServiceForParticularNumberOfDays(itemService,2);
        assertEquals(3, itemService.getCurrentSellIn());
        assertEquals(50, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("Verify if sell in date exceeds to negative number, the quality must remain at zero as no value after concert")
    void givenIHaveExpirecBackstagePass_whenIUpdateQuality_qualityRemainsZero() {
        item = ItemToServiceFactory.registerItem(ITEM_NAME, 10, 40);
        itemService = ItemToServiceFactory.getItemService(item);
        runServiceForParticularNumberOfDays(itemService,5);
        assertEquals(5, itemService.getCurrentSellIn());
        assertEquals(50, itemService.getCurrentQuality());
        runServiceForParticularNumberOfDays(itemService,20);
        assertEquals(-15, itemService.getCurrentSellIn());
        assertEquals(0, itemService.getCurrentQuality());
    }


}
