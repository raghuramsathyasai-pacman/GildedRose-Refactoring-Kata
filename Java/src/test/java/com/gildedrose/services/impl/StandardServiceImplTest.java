package com.gildedrose.services.impl;

import com.gildedrose.Item;
import com.gildedrose.factory.ItemToServiceFactory;
import com.gildedrose.services.ItemService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.gildedrose.TexttestFixture.ItemServiceTestsUtils.runServiceForParticularNumberOfDays;
import static com.gildedrose.TexttestFixture.ItemServiceTestsUtils.runServiceTillHitMinQuality;
import static org.junit.jupiter.api.Assertions.*;

class StandardServiceImplTest {

    private static final String ITEM_NAME = "+5 Dexterity Vest";
    private static final int INITIAL_SELL_IN = 10;
    private static final int INITIAL_QUALITY = 20;

    private Item item;
    private ItemService itemService;

    @BeforeEach
    void setUp() {
        item = new Item(ITEM_NAME, INITIAL_SELL_IN, INITIAL_QUALITY);
        itemService = new StandardServiceImpl(item);
    }

    @AfterEach
    void tearDown() {
        ItemToServiceFactory.clearItemService();
    }

    @Test
    @DisplayName("Factory resolves an unknown item name to the standard service")
    void givenAStandardItemName_whenRegistered_thenFactoryReturnsStandardService() {
        Item registered = ItemToServiceFactory.registerItem(ITEM_NAME, INITIAL_SELL_IN, INITIAL_QUALITY);
        assertTrue(ItemToServiceFactory.getItemService(registered) instanceof StandardServiceImpl);
    }

    @Test
    @DisplayName("Quality and sellIn both drop by 1 after a single day")
    void givenAStandardItem_whenOneDayPasses_thenQualityAndSellInDropByOne() {
        itemService.updateQuality();
        assertEquals(INITIAL_SELL_IN - 1, itemService.getCurrentSellIn());
        assertEquals(INITIAL_QUALITY - 1, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("Quality drops by 1 per day until the sell-by date")
    void givenAStandardItem_whenDaysPassBeforeSellByDate_thenQualityDropsByOnePerDay() {
        runServiceForParticularNumberOfDays(itemService, INITIAL_SELL_IN);
        assertEquals(0, itemService.getCurrentSellIn());
        assertEquals(INITIAL_QUALITY - INITIAL_SELL_IN, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("Quality drops twice as fast once the sell-by date has passed")
    void givenAStandardItem_whenSellByDateHasPassed_thenQualityDropsByTwoPerDay() {
        runServiceForParticularNumberOfDays(itemService, INITIAL_SELL_IN);
        int qualityAtSellByDate = itemService.getCurrentQuality();

        runServiceForParticularNumberOfDays(itemService, 2);

        assertEquals(-2, itemService.getCurrentSellIn());
        assertEquals(qualityAtSellByDate - 4, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("Quality never goes below zero, but sellIn keeps decreasing")
    void givenAStandardItem_whenManyDaysPass_thenQualityStaysAtZero() {
        // 10 days at -1 (quality 10), then 5 days at -2 reaches 0; run well beyond that
        runServiceForParticularNumberOfDays(itemService, 30);
        assertEquals(INITIAL_SELL_IN - 30, itemService.getCurrentSellIn());
        assertEquals(0, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("A double drop on quality 1 after the sell-by date clamps to zero")
    void givenAnExpiredItemWithQualityOne_whenOneDayPasses_thenQualityIsZeroNotNegative() {
        item = new Item(ITEM_NAME, 0, 1);
        itemService = new StandardServiceImpl(item);

        itemService.updateQuality();

        assertEquals(-1, itemService.getCurrentSellIn());
        assertEquals(0, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("An item that already has zero quality only has its sellIn decreased")
    void givenAStandardItemWithZeroQuality_whenOneDayPasses_thenOnlySellInDecreases() {
        item = new Item(ITEM_NAME, INITIAL_SELL_IN, 0);
        itemService = new StandardServiceImpl(item);

        itemService.updateQuality();

        assertEquals(INITIAL_SELL_IN - 1, itemService.getCurrentSellIn());
        assertEquals(0, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("Days needed to reach zero quality are 10 normal days plus 5 expired days")
    void givenAStandardItem_whenRunTillMinQuality_thenTakesFifteenDays() {
        runServiceTillHitMinQuality(itemService);
        assertEquals(INITIAL_SELL_IN - 15, itemService.getCurrentSellIn());
        assertEquals(0, itemService.getCurrentQuality());
    }

    @Test
    @DisplayName("A conjured item loses quality twice as fast as a standard item")
    void givenStandardAndConjuredItems_whenSameDaysPass_thenStandardLosesHalfAsMuch() {
        Item standard = ItemToServiceFactory.registerItem(ITEM_NAME, INITIAL_SELL_IN, INITIAL_QUALITY);
        Item conjured = ItemToServiceFactory.registerItem("Conjured Mana Cake", INITIAL_SELL_IN, INITIAL_QUALITY);
        ItemService standardService = ItemToServiceFactory.getItemService(standard);
        ItemService conjuredService = ItemToServiceFactory.getItemService(conjured);

        runServiceForParticularNumberOfDays(standardService, 5);
        runServiceForParticularNumberOfDays(conjuredService, 5);

        assertEquals(INITIAL_QUALITY - 5, standardService.getCurrentQuality());
        assertEquals(INITIAL_QUALITY - 10, conjuredService.getCurrentQuality());
    }
}
