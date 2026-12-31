package com.AirBnb.projects.airbnb_app.stratery;

import com.AirBnb.projects.airbnb_app.entity.Inventory;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@RequiredArgsConstructor
public class OccupancyPricingStratery implements PricingStratery {

    private final PricingStratery wrapped;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);

        double occupancy = (double) inventory.getBookedCount() / inventory.getTotalCount();
        double increase = Math.max(0, occupancy - 0.5) * 0.6;

        return price.multiply(BigDecimal.valueOf(1 + increase))
                .setScale(2, RoundingMode.HALF_UP);
    }
}