package com.AirBnb.projects.airbnb_app.stratery;

import com.AirBnb.projects.airbnb_app.entity.Inventory;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class HolidayPricingStratery implements PricingStratery {

    private final PricingStratery wrapped;
    private final HolidayCalendar calendar;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);
        return calendar.isHoliday(inventory.getDate())
                ? price.multiply(BigDecimal.valueOf(1.25))
                : price;
    }
}