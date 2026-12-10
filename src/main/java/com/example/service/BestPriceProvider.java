package com.example.service;

import com.example.helper.Commodity;
import com.example.helper.Shop;

public interface BestPriceProvider {
    void priceUpdate(Shop shop, Commodity commodity, double price);
    double minPrice(Commodity commodity);
    double maxPrice(Commodity commodity);
}
