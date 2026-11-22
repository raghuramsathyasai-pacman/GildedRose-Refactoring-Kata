package com.gildedrose.factory;

import com.gildedrose.Item;
import com.gildedrose.services.ItemService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.logging.Logger;

public class ItemToServiceFactoryTests {
    private static final Logger logger = Logger.getLogger(String.valueOf(ItemToServiceFactoryTests.class));
    private static Item[] items = new Item[] {
        new Item("+5 Dexterity Vest", 10, 20), //
        new Item("Aged Brie", 2, 0), //
        new Item("Elixir of the Mongoose", 5, 7), //
        new Item("Sulfuras, Hand of Ragnaros", 0, 80), //
        new Item("Sulfuras, Hand of Ragnaros", -1, 80),
        new Item("Backstage passes to a TAFKAL80ETC concert", 15, 20),
        new Item("Backstage passes to a TAFKAL80ETC concert", 5, 49),
        new Item("Backstage passes to a TAFKAL60ETC concert", 10, 49),
        new Item("Backstage passes to a TAFKAL40ETC concert", 5, 49),
        // this conjured item does not work properly yet
        new Item("Conjured Mana Cake", 3, 6) };

    @BeforeEach
    void setUp() {
        ItemToServiceFactory.itemToServiceMapper.clear();
    }


    @Test
    public void givenItems_whenIRegisterItems_noExceptionThrown() {
        Arrays.stream(items).forEach(item -> ItemToServiceFactory.registerItem(item.name, item.sellIn, item.quality));
        ItemToServiceFactory.itemToServiceMapper.forEach((key, value) -> logger.info(key + " : " + value));
    }
}
