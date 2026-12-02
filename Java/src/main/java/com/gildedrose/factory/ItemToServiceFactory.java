package com.gildedrose.factory;

import com.gildedrose.Item;
import com.gildedrose.services.ItemService;
import com.gildedrose.services.impl.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class ItemToServiceFactory {
    public static ConcurrentHashMap<Item, ItemService> itemToServiceMapper = new ConcurrentHashMap<>();
    private static final List<Map.Entry<String, Function<Item, ItemService>>> ITEM_SERVICE_FACTORIES = List.of(
        Map.entry("Aged Brie", AgedBrieServiceImpl::new),
        Map.entry("Backstage passes", BackStagePassServiceImpl::new),
        Map.entry("Sulfuras", SulfurasServiceImpl::new),
        Map.entry("Conjured", ConjuredServiceImpl::new)
    );

    public static Item registerItem(String name, int sellIn, int quality) {
        Item item = new Item(name, sellIn, quality);
        return registerItem(item);
    }

    public static Item registerItem(Item item) {
        ItemService itemService = getValidItemService(item);
        validateItem(item,itemService);
        itemToServiceMapper.put(item, itemService);
        return item;
    }

    public static ItemService getItemService(Item item) {
        return itemToServiceMapper.getOrDefault(item, null);
    }

    public static void clearItemService() {
        itemToServiceMapper.clear();
    }

    private static ItemService getValidItemService(Item item) {
        return ITEM_SERVICE_FACTORIES.stream()
            .filter(entry -> item.name.contains(entry.getKey()))
            .map(entry -> entry.getValue().apply(item))
            .findFirst()
            .orElseGet(() -> new StandardServiceImpl(item));
    }

    public static Map<Item, ItemService> getItemToServiceMapper(Item[] items) {
        ConcurrentHashMap<Item, ItemService> itemToServiceMapper = new ConcurrentHashMap<>();
        Arrays.stream(items).forEach(item -> {
            itemToServiceMapper.put(item, getValidItemService(item));
            registerItem(item);
        });
        return itemToServiceMapper;
    }

    private static void validateItem(Item item, ItemService itemService) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        if (itemService == null) {
            throw new IllegalArgumentException("Item service cannot be null");
        }
        if (item.quality > itemService.getMaxQuality()) {
            throw new IllegalArgumentException("Item initial quality cannot exceed " + itemService.getMaxQuality());
        }
        if (item.quality < 0) {
            throw new IllegalArgumentException("Item initial quality cannot be less than 0");
        }
    }
}
