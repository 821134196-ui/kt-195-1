package com.lab.chem.requisition.service;

import java.math.BigDecimal;

public interface RequisitionLimitService {

    void checkAndIncrementLimit(Long materialId, String userId, BigDecimal quantity);

    void resetMonthlyLimits();

    void resetWeeklyLimits();
}
