package com.gildedrose.services.impl;

import com.gildedrose.Item;
import com.gildedrose.factory.ItemToServiceFactory;
import com.gildedrose.services.ItemService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static com.gildedrose.TexttestFixture.ItemServiceTestsUtils.runServiceTillHitMaxQuality;
import static com.gildedrose.TexttestFixture.ItemServiceTestsUtils.runServiceTillHitMinQuality;

class AgedBrieServiceImplTest {
    private static final String ITEM_NAME = "Aged Brie Window";
    private static final String WRONG_ITEM_NAME = "Agd Brie Window";
    private static final int INITIAL_SELL_IN = 20;
    private static final int INITIAL_QUALITY = 40;

    private Item item;
    private ItemService itemService;

    @BeforeEach
    void setUp() {
        ItemToServiceFactory.clearItemService();
    }

    @Test
    @DisplayName( "Given an item with name Aged Brie Window, when I update quality, quality increases by 1, sellIn decreases by 1")
    public void givenItem_whenIUpdateQuality_qualityIncreases() {
        Item item = ItemToServiceFactory.registerItem(ITEM_NAME, INITIAL_SELL_IN, INITIAL_QUALITY);
        itemService = ItemToServiceFactory.getItemService(item);
        Assertions.assertTrue(itemService instanceof AgedBrieServiceImpl, "ItemService is not AgedBrieServiceImpl");
        itemService.updateQuality();
        Assertions.assertEquals(41, item.quality, "Quality is not increased");
    }

    @Test
    @DisplayName( "Given an item with name Aged Brie Window, when I update till I hit max quality, then existing quality remains the same with no increment")
    public void givenItem_whenIUpdateQuality_qualityDoesNotIncrease() {
        Item item = ItemToServiceFactory.registerItem(ITEM_NAME, INITIAL_SELL_IN, INITIAL_QUALITY);
        itemService = ItemToServiceFactory.getItemService(item);
        Assertions.assertTrue(itemService instanceof AgedBrieServiceImpl, "ItemService is not AgedBrieServiceImpl");
        runServiceTillHitMaxQuality(itemService);
        Assertions.assertEquals(50, item.quality, "Quality did not reach max");
        Assertions.assertEquals(10, item.sellIn, "SellIn did not decrease correctly");
        itemService.updateQuality();
        Assertions.assertEquals(50, item.quality, "Quality did increase");
    }

    @Test
    @DisplayName( "Given an item with name Agd Brie Window, when I get item service it must be standard item service")
    public void givenItem_whenIRetrieveService_serviceMustBeStandardItemService() {
        Item item = ItemToServiceFactory.registerItem(WRONG_ITEM_NAME, 15, 25);
        itemService = ItemToServiceFactory.getItemService(item);
        Assertions.assertFalse(itemService instanceof AgedBrieServiceImpl, "Should be standard item service");
        Assertions.assertTrue(itemService instanceof StandardServiceImpl, "ItemService is not StandardServiceImpl");
    }

    @Test
    @DisplayName( "Given an item with name Agd Brie Window, when I get item service it must be standard item service")
    public void givenItem_whenIUpdateQualityTillMax_qualityStaysAtMax() {
        Item item = ItemToServiceFactory.registerItem(WRONG_ITEM_NAME, 15, 25);
        itemService = ItemToServiceFactory.getItemService(item);
        Assertions.assertFalse(itemService instanceof AgedBrieServiceImpl, "Should be standard item service");
        Assertions.assertTrue(itemService instanceof StandardServiceImpl, "ItemService is not StandardServiceImpl");
        runServiceTillHitMinQuality(itemService);
        Assertions.assertEquals(0, item.quality, "Quality did not reach min");
    }

    @Test
    @DisplayName("Given an item with name Aged Brie Window, when initial quality is more than 50, it should throw error")
    public void givenItem_whenISetInitialQualityAboveThreshold_thenExceptionIsThrown() {
        Item item = ItemToServiceFactory.registerItem(ITEM_NAME, INITIAL_SELL_IN, 90);
        itemService = ItemToServiceFactory.getItemService(item);
        Assertions.assertThrows(IllegalArgumentException.class, () -> itemService.updateQuality());
    }

    @Test
    @DisplayName("Given an item with name Aged Brie Window with zero quality, quality must increase by 1")
    public void givenItemWithZeroQuality_whenIUpdateQuality_qualityIncreases() {
        Item item = ItemToServiceFactory.registerItem(ITEM_NAME, INITIAL_SELL_IN, 0);
        itemService = ItemToServiceFactory.getItemService(item);
        Assertions.assertTrue(itemService instanceof AgedBrieServiceImpl, "ItemService is not AgedBrieServiceImpl");
        itemService.updateQuality();
        Assertions.assertEquals(1, item.quality, "Quality is not increased");
    }

    @Test
    @DisplayName("Given an item with name Aged Brie Window with negative sell in, quality must increase by 1")
    public void givenItemWithNegativeSellIn_whenIUpdateQuality_qualityIncreases() {
        Item item = ItemToServiceFactory.registerItem(ITEM_NAME, -1, INITIAL_QUALITY);
        itemService = ItemToServiceFactory.getItemService(item);
        Assertions.assertTrue(itemService instanceof AgedBrieServiceImpl, "ItemService is not AgedBrieServiceImpl");
        itemService.updateQuality();
        Assertions.assertEquals(INITIAL_QUALITY + 2, item.quality, "Quality is not increased");
    }

}
