package com.AirBnb.projects.airbnb_app.stratery;

import com.AirBnb.projects.airbnb_app.entity.Inventory;
import com.AirBnb.projects.airbnb_app.entity.NightCharge;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
@Service
public class PricingService {

    private final HolidayCalendar holidayCalendar;

    public NightCharge calculateCharge(Inventory inventory) {
        PricingStratery base = new BasePricingStratery();
        PricingStratery surge = new SurgePricingStratery(base);
        PricingStratery occupancy = new OccupancyPricingStratery(surge);
        PricingStratery urgency = new UrgencyPricingStratery(occupancy);
        PricingStratery holiday = new HolidayPricingStratery(urgency, holidayCalendar);

        BigDecimal b = base.calculatePrice(inventory);
        BigDecimal s = surge.calculatePrice(inventory);
        BigDecimal o = occupancy.calculatePrice(inventory);
        BigDecimal u = urgency.calculatePrice(inventory);
        BigDecimal h = holiday.calculatePrice(inventory);

        return new NightCharge(inventory.getDate(), b, s.subtract(b),
                o.subtract(s), u.subtract(o), h.subtract(u), h);
    }

    public BigDecimal calculateDynamicPricing(Inventory inventory) {
        return calculateCharge(inventory).getTotal();
    }

    // sum of prices for this inventory list
    public BigDecimal calculateTotalPrice(List<Inventory> inventoryList) {
        return inventoryList.stream()
                .map(this::calculateDynamicPricing)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}