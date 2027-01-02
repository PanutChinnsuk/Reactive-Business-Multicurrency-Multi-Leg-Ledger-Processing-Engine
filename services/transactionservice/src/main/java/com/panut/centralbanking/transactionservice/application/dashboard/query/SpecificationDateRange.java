package com.panut.centralbanking.transactionservice.application.dashboard.query;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public enum SpecificationDateRange {
    LAST_YEAR(LocalDateTime.now().minusYears(1)),
    LAST_MONTH(LocalDateTime.now().minusMonths(1)),
    LAST_DAY(LocalDateTime.now().minusDays(1));


    private LocalDateTime minDate;
    private LocalDateTime maxDate;

    SpecificationDateRange(LocalDateTime minDate) {
        this.minDate = minDate;
        this.maxDate = LocalDateTime.now();
    }
}
