package com.AirBnb.projects.airbnb_app.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NightCharge {
    private LocalDate stayDate;
    private BigDecimal basePrice;
    private BigDecimal surgeCharge;
    private BigDecimal occupancyCharge;
    private BigDecimal urgencyCharge;
    private BigDecimal holidayCharge;
    private BigDecimal total;
}