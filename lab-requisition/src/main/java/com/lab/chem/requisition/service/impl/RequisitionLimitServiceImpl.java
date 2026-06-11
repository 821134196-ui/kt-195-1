package com.lab.chem.requisition.service.impl;

import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.requisition.domain.RequisitionLimit;
import com.lab.chem.requisition.repository.RequisitionLimitRepository;
import com.lab.chem.requisition.service.RequisitionLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RequisitionLimitServiceImpl implements RequisitionLimitService {

    private static final int DEFAULT_MONTHLY_LIMIT = 30;
    private static final int DEFAULT_WEEKLY_LIMIT = 10;

    private final RequisitionLimitRepository limitRepository;

    @Override
    @Transactional
    public void checkAndIncrementLimit(Long materialId, String userId, BigDecimal quantity) {
        String periodMonth = formatPeriodMonth();
        String periodWeek = formatPeriodWeek();

        RequisitionLimit limit = limitRepository.findByMaterialIdAndUserId(materialId, userId)
                .orElseGet(() -> createDefaultLimit(materialId, userId, periodMonth, periodWeek));

        if (!periodMonth.equals(limit.getPeriodMonth())) {
            limit.setPeriodMonth(periodMonth);
            limit.setMonthlyUsed(0);
        }
        if (!periodWeek.equals(limit.getPeriodWeek())) {
            limit.setPeriodWeek(periodWeek);
            limit.setWeeklyUsed(0);
        }

        int qtyInt = quantity.setScale(0, java.math.RoundingMode.HALF_UP).intValue();
        if (limit.getMonthlyUsed() + qtyInt > limit.getMonthlyLimit()) {
            throw new BusinessException("超过月度领用限额: 月限额=" + limit.getMonthlyLimit()
                    + ", 已用=" + limit.getMonthlyUsed() + ", 本次=" + qtyInt);
        }
        if (limit.getWeeklyUsed() + qtyInt > limit.getWeeklyLimit()) {
            throw new BusinessException("超过周度领用限额: 周限额=" + limit.getWeeklyLimit()
                    + ", 已用=" + limit.getWeeklyUsed() + ", 本次=" + qtyInt);
        }

        limit.setMonthlyUsed(limit.getMonthlyUsed() + qtyInt);
        limit.setWeeklyUsed(limit.getWeeklyUsed() + qtyInt);
        limitRepository.save(limit);

        log.info("领用限额检查通过: materialId={}, userId={}, monthlyUsed={}, weeklyUsed={}",
                materialId, userId, limit.getMonthlyUsed(), limit.getWeeklyUsed());
    }

    @Override
    @Scheduled(cron = "0 0 0 1 * ?")
    @Transactional
    public void resetMonthlyLimits() {
        String currentMonth = formatPeriodMonth();
        List<RequisitionLimit> allLimits = limitRepository.findAll();
        for (RequisitionLimit limit : allLimits) {
            if (!currentMonth.equals(limit.getPeriodMonth())) {
                limit.setPeriodMonth(currentMonth);
                limit.setMonthlyUsed(0);
                limitRepository.save(limit);
            }
        }
        log.info("月度领用限额重置完成: periodMonth={}", currentMonth);
    }

    @Override
    @Scheduled(cron = "0 0 0 ? * MON")
    @Transactional
    public void resetWeeklyLimits() {
        String currentWeek = formatPeriodWeek();
        List<RequisitionLimit> allLimits = limitRepository.findAll();
        for (RequisitionLimit limit : allLimits) {
            if (!currentWeek.equals(limit.getPeriodWeek())) {
                limit.setPeriodWeek(currentWeek);
                limit.setWeeklyUsed(0);
                limitRepository.save(limit);
            }
        }
        log.info("周度领用限额重置完成: periodWeek={}", currentWeek);
    }

    private RequisitionLimit createDefaultLimit(Long materialId, String userId,
                                                 String periodMonth, String periodWeek) {
        RequisitionLimit limit = new RequisitionLimit();
        limit.setMaterialId(materialId);
        limit.setUserId(userId);
        limit.setMonthlyLimit(DEFAULT_MONTHLY_LIMIT);
        limit.setMonthlyUsed(0);
        limit.setWeeklyLimit(DEFAULT_WEEKLY_LIMIT);
        limit.setWeeklyUsed(0);
        limit.setPeriodMonth(periodMonth);
        limit.setPeriodWeek(periodWeek);
        return limitRepository.save(limit);
    }

    private String formatPeriodMonth() {
        LocalDate now = LocalDate.now();
        return String.format("%d-%02d", now.getYear(), now.getMonthValue());
    }

    private String formatPeriodWeek() {
        LocalDate now = LocalDate.now();
        int weekNum = now.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        return String.format("%d-W%02d", now.getYear(), weekNum);
    }
}
