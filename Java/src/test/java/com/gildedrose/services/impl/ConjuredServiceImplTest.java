package com.gildedrose.services.impl;

import com.gildedrose.Item;
import com.gildedrose.factory.ItemToServiceFactory;
import com.gildedrose.services.ItemService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.gildedrose.TexttestFixture.ItemServiceTestsUtils.runServiceForParticularNumberOfDays;
import static org.junit.jupiter.api.Assertions.*;

class ConjuredServiceImplTest {

    private static final String ITEM_NAME = "Conjured Mana Cake";
    private static final String STANDARD_ITEM_NAME = "Mana Cake";
    private static final int INITIAL_SELL_IN = 20;
    private static final int INITIAL_QUALITY = 20;

    private Item item;
    private ItemService itemService;

    @BeforeEach
    void setUp() {
        item = ItemToServiceFactory.registerItem(ITEM_NAME, INITIAL_SELL_IN, INITIAL_QUALITY);
        itemService = ItemToServiceFactory.getItemService(item);
    }

    @AfterEach
    void tearDown() {
        ItemToServiceFactory.clearItemService();
    }

    @Test
    @DisplayName("Factory resolves a conjured item name to the conjured service")
    void givenAConjuredItemName_whenRegistered_thenFactoryReturnsConjuredService() {
        assertTrue(itemService instanceof ConjuredServiceImpl);
    }

    @Test
    @DisplayName("Verify if conjured items will reduce in value according to date reduction")
    void givenIHaveAConjuredItem_whenIDecreaseSellIn_QualityMustDoubleReduce() {
        runServiceForParticularNumberOfDays(itemService, 10);
        assertEquals(INITIAL_SELL_IN - 10, itemService.getCurrentSellIn());
        assertEquals(INITIAL_QUALITY - 20, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("Verify if conjured items will reduce in value according to date reduction and stays at zero after quality reaches zero")
    void givenIHaveAConjuredItem_whenIDecreaseSellIn_QualityMustDoubleReduceTillZeroAndNotReduce() {
        runServiceForParticularNumberOfDays(itemService, 10);
        assertEquals(INITIAL_SELL_IN - 10, itemService.getCurrentSellIn());
        assertEquals(0, itemService.getCurrentQuality());

        runServiceForParticularNumberOfDays(itemService, 4);
        assertEquals(INITIAL_SELL_IN - 14, itemService.getCurrentSellIn());
        assertEquals(0, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("Verify if conjured item will reduce double the value of a standard quality item")
    void givenIHaveAConjuredItem_whenIDecreaseSellIn_QualityMustDoubleReduceForConjuredItemToStandardItem() {
        Item standardItem = ItemToServiceFactory.registerItem(STANDARD_ITEM_NAME, INITIAL_SELL_IN, INITIAL_QUALITY);
        ItemService standardItemService = ItemToServiceFactory.getItemService(standardItem);

        runServiceForParticularNumberOfDays(standardItemService, 10);
        runServiceForParticularNumberOfDays(itemService, 10);

        assertEquals(INITIAL_SELL_IN - 10, standardItemService.getCurrentSellIn());
        assertEquals(INITIAL_QUALITY - 10, standardItemService.getCurrentQuality());
        assertEquals(INITIAL_SELL_IN - 10, itemService.getCurrentSellIn());
        assertEquals(INITIAL_QUALITY - 20, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("Quality drops by 4 per day once the sell-by date has passed")
    void givenAConjuredItem_whenSellByDateHasPassed_thenQualityDropsByFourPerDay() {
        item = ItemToServiceFactory.registerItem(ITEM_NAME, 2, INITIAL_QUALITY);
        itemService = ItemToServiceFactory.getItemService(item);

        // Before the sell-by date: -2 per day
        runServiceForParticularNumberOfDays(itemService, 2);
        assertEquals(0, itemService.getCurrentSellIn());
        assertEquals(INITIAL_QUALITY - 4, itemService.getCurrentQuality());

        // After the sell-by date: -4 per day
        runServiceForParticularNumberOfDays(itemService, 2);
        assertEquals(-2, itemService.getCurrentSellIn());
        assertEquals(INITIAL_QUALITY - 4 - 8, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("A quadruple drop after the sell-by date clamps quality at zero")
    void givenAnExpiredConjuredItemWithLowQuality_whenOneDayPasses_thenQualityIsZeroNotNegative() {
        item = ItemToServiceFactory.registerItem(ITEM_NAME, 0, 3);
        itemService = ItemToServiceFactory.getItemService(item);

        itemService.updateQuality();

        assertEquals(-1, itemService.getCurrentSellIn());
        assertEquals(0, itemService.getCurrentQuality());
    }
}
