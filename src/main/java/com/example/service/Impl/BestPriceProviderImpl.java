package com.example.service.Impl;

import com.example.exception.CommodityNotFoundException;
import com.example.helper.Commodity;
import com.example.helper.EmptyPolicy;
import com.example.helper.Shop;
import com.example.service.BestPriceProvider;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BestPriceProviderImpl implements BestPriceProvider {

    private static final class CommodityBook {
        final ConcurrentMap<Shop, Double> shopToPrice = new ConcurrentHashMap<>();
        final ConcurrentSkipListMap<Double, AtomicInteger> priceCounts = new ConcurrentSkipListMap<>();
    }

    private final EnumMap<Commodity, CommodityBook> books = new EnumMap<>(Commodity.class);
    private final EmptyPolicy emptyPolicy;

    public BestPriceProviderImpl(EmptyPolicy emptyPolicy) {
        this.emptyPolicy = Objects.requireNonNull(emptyPolicy, "emptyPolicy");
        for (Commodity c : Commodity.values()) {
            books.put(c, new CommodityBook());
        }
    }

    @Override
    public void priceUpdate(Shop shop, Commodity commodity, double price) {
        if (shop == null || commodity == null){
            throw new IllegalArgumentException("shop/commodity must be non-null");
        }

        CommodityBook book = books.get(commodity);
        if (book == null) {
            throw new CommodityNotFoundException("Commodity not found: " + commodity);
        }

        Double prev = book.shopToPrice.put(shop, price);
        if (prev != null && Objects.equals(prev, price)) {
            return;
        }

        if (prev != null) {
            book.priceCounts.computeIfPresent(prev, (k, counter) -> {
                int v = counter.decrementAndGet();
                return v <= 0 ? null : counter;
            });
        }



        book.priceCounts.compute(price, (k, counter) -> {
            if (counter == null){
                return new AtomicInteger(1);
            }
            counter.incrementAndGet();
            return counter;
        });
    }

    @Override
    public double minPrice(Commodity commodity) {
        if (commodity == null) throw new IllegalArgumentException("commodity must be non-null");
        CommodityBook book = books.get(commodity);
        Map.Entry<Double, AtomicInteger> e = book.priceCounts.firstEntry();
        return e.getKey();


    }

    @Override
    public double maxPrice(Commodity commodity) {
        if (commodity == null) throw new IllegalArgumentException("commodity must be non-null");
        CommodityBook book = books.get(commodity);
        Map.Entry<Double, AtomicInteger> e = book.priceCounts.lastEntry();
        if (e == null) {
            if (emptyPolicy == EmptyPolicy.THROW) throw new IllegalStateException("No prices for " + commodity);
            return Double.NaN;
        }
        return e.getKey();

    }
}
