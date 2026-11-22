package com.gildedrose.services.impl;

import com.gildedrose.Item;
import com.gildedrose.factory.ItemToServiceFactory;
import com.gildedrose.services.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.gildedrose.TexttestFixture.ItemServiceTestsUtils.runServiceForParticularNumberOfDays;
import static org.junit.jupiter.api.Assertions.*;

class SulfurasServiceImplTest {

    private static final String ITEM_NAME = "Sulfuras, Hand of Ragnaros";
    private static final String WRONG_ITEM_NAME = "Sufuras, Hand of Ragnaros";
    private static final int INITIAL_SELL_IN = 0;
    private static final int INITIAL_QUALITY = 80;

    private Item item;
    private ItemService itemService;

    @BeforeEach
    void setUp() {
        item = new Item(ITEM_NAME, INITIAL_SELL_IN, INITIAL_QUALITY);
        itemService = new SulfurasServiceImpl(item);
    }

    @Test
    @DisplayName("Verify that Sulfuras item quality and sellIn never change")
    void givenASulfurasItem_whenIUpdateQuality_qualityAndSellInDoesNotChange() {
        itemService.updateQuality();
        assertEquals(INITIAL_SELL_IN-1, itemService.getCurrentSellIn());
        assertEquals(INITIAL_QUALITY, itemService.getCurrentQuality());
        runServiceForParticularNumberOfDays(itemService, 10);
    }

    @Test
    @DisplayName("Verify that Only Standard item service is created if sulfuras is not passed")
    void givenASulfurasItemWithWrongName_whenIUpdateQuality_qualityAndSellInDoesNotChange() {
        var newitem = ItemToServiceFactory.registerItem(WRONG_ITEM_NAME, 10, 40);
        var newitemService = ItemToServiceFactory.getItemService(newitem);
        assertTrue(newitemService instanceof StandardServiceImpl);
        newitemService.updateQuality();
        assertEquals(9, newitemService.getCurrentSellIn());
        assertEquals(39, newitemService.getCurrentQuality());
    }
}
