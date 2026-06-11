package com.lab.chem.waste.service.impl;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.enums.WasteStatus;
import com.lab.chem.common.enums.WasteType;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.common.util.BarcodeUtil;
import com.lab.chem.waste.domain.WasteDisposalOrder;
import com.lab.chem.waste.domain.WasteRecord;
import com.lab.chem.waste.repository.WasteDisposalOrderRepository;
import com.lab.chem.waste.repository.WasteRecordRepository;
import com.lab.chem.waste.service.WasteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WasteServiceImpl implements WasteService {

    private final WasteRecordRepository wasteRecordRepository;
    private final WasteDisposalOrderRepository disposalOrderRepository;

    @Override
    @Transactional
    public WasteRecord registerWaste(WasteRecord record) {
        record.setWasteNo(BarcodeUtil.generateWasteBarcode());
        record.setStatus(WasteStatus.REGISTERED);
        return wasteRecordRepository.save(record);
    }

    @Override
    @Transactional
    public WasteRecord submitForDisposal(Long recordId) {
        WasteRecord record = getWasteRecordOrThrow(recordId);
        if (record.getStatus() != WasteStatus.REGISTERED) {
            throw new BusinessException("只有登记状态的废弃物才能提交处置，当前状态: " + record.getStatus());
        }
        record.setStatus(WasteStatus.PENDING_DISPOSAL);
        return wasteRecordRepository.save(record);
    }

    @Override
    @Transactional
    public WasteDisposalOrder createDisposalOrder(Long disposalCompanyId, String disposalCompanyName,
                                                   List<Long> wasteRecordIds,
                                                   BigDecimal totalWeight, LocalDate pickupDate,
                                                   String transportVehicle, String transportDriver) {
        List<WasteRecord> records = wasteRecordRepository.findByIdIn(wasteRecordIds);
        if (records.size() != wasteRecordIds.size()) {
            throw new BusinessException("部分废弃物记录不存在");
        }
        for (WasteRecord r : records) {
            if (r.getStatus() != WasteStatus.REGISTERED && r.getStatus() != WasteStatus.PENDING_DISPOSAL) {
                throw new BusinessException("废弃物 " + r.getWasteNo() + " 状态不允许创建处置单，当前状态: " + r.getStatus());
            }
        }

        WasteDisposalOrder order = new WasteDisposalOrder();
        order.setDisposalNo(BarcodeUtil.generateDisposalBarcode());
        order.setDisposalCompanyId(disposalCompanyId);
        order.setDisposalCompanyName(disposalCompanyName);
        order.setWasteRecordIds(wasteRecordIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        order.setTotalWeight(totalWeight);
        order.setPickupDate(pickupDate);
        order.setTransportVehicle(transportVehicle);
        order.setTransportDriver(transportDriver);
        order.setStatus(WasteStatus.PENDING_DISPOSAL);
        WasteDisposalOrder saved = disposalOrderRepository.save(order);

        for (WasteRecord r : records) {
            r.setStatus(WasteStatus.PENDING_DISPOSAL);
            r.setDisposalOrderId(saved.getId());
            wasteRecordRepository.save(r);
        }

        return saved;
    }

    @Override
    @Transactional
    public WasteDisposalOrder startTransit(Long orderId) {
        WasteDisposalOrder order = getDisposalOrderOrThrow(orderId);
        if (order.getStatus() != WasteStatus.PENDING_DISPOSAL) {
            throw new BusinessException("只有待处置状态的处置单才能开始运输，当前状态: " + order.getStatus());
        }
        order.setStatus(WasteStatus.IN_TRANSIT);
        WasteDisposalOrder saved = disposalOrderRepository.save(order);

        List<Long> recordIds = parseWasteRecordIds(order.getWasteRecordIds());
        List<WasteRecord> records = wasteRecordRepository.findByIdIn(recordIds);
        for (WasteRecord r : records) {
            r.setStatus(WasteStatus.IN_TRANSIT);
            wasteRecordRepository.save(r);
        }

        return saved;
    }

    @Override
    @Transactional
    public WasteDisposalOrder confirmDisposal(Long orderId, String certificateNo) {
        WasteDisposalOrder order = getDisposalOrderOrThrow(orderId);
        if (order.getStatus() != WasteStatus.IN_TRANSIT) {
            throw new BusinessException("只有运输中的处置单才能确认处置完成，当前状态: " + order.getStatus());
        }
        order.setStatus(WasteStatus.DISPOSED);
        order.setCertificateNo(certificateNo);
        WasteDisposalOrder saved = disposalOrderRepository.save(order);

        List<Long> recordIds = parseWasteRecordIds(order.getWasteRecordIds());
        List<WasteRecord> records = wasteRecordRepository.findByIdIn(recordIds);
        for (WasteRecord r : records) {
            r.setStatus(WasteStatus.DISPOSED);
            wasteRecordRepository.save(r);
        }

        return saved;
    }

    @Override
    public WasteRecord getWasteRecord(Long id) {
        return getWasteRecordOrThrow(id);
    }

    @Override
    public PageResult<WasteRecord> getWasteRecords(PageQuery pageQuery) {
        PageRequest pageRequest = buildPageRequest(pageQuery);
        Page<WasteRecord> page = wasteRecordRepository.findAll(pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    public PageResult<WasteRecord> searchWasteRecords(String keyword, WasteType wasteType,
                                                       WasteStatus status, HazardLevel hazardLevel,
                                                       PageQuery pageQuery) {
        PageRequest pageRequest = buildPageRequest(pageQuery);
        Page<WasteRecord> page = wasteRecordRepository.search(keyword, wasteType, status, hazardLevel, pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    public WasteDisposalOrder getDisposalOrder(Long id) {
        return getDisposalOrderOrThrow(id);
    }

    @Override
    public PageResult<WasteDisposalOrder> getDisposalOrders(PageQuery pageQuery) {
        PageRequest pageRequest = buildPageRequest(pageQuery);
        Page<WasteDisposalOrder> page = disposalOrderRepository.findAll(pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    @Override
    public PageResult<WasteDisposalOrder> searchDisposalOrders(String keyword, WasteStatus status,
                                                                PageQuery pageQuery) {
        PageRequest pageRequest = buildPageRequest(pageQuery);
        Page<WasteDisposalOrder> page = disposalOrderRepository.search(keyword, status, pageRequest);
        return PageResult.of(page.getTotalElements(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getContent());
    }

    private WasteRecord getWasteRecordOrThrow(Long id) {
        return wasteRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException("废弃物记录不存在: " + id));
    }

    private WasteDisposalOrder getDisposalOrderOrThrow(Long id) {
        return disposalOrderRepository.findById(id)
                .orElseThrow(() -> new BusinessException("处置单不存在: " + id));
    }

    private List<Long> parseWasteRecordIds(String wasteRecordIds) {
        return Arrays.stream(wasteRecordIds.split(","))
                .map(String::trim)
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }

    private PageRequest buildPageRequest(PageQuery pageQuery) {
        Sort.Direction direction = "ASC".equalsIgnoreCase(pageQuery.getSortDir())
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(pageQuery.getPageNum() - 1, pageQuery.getPageSize(),
                Sort.by(direction, pageQuery.getSortBy()));
    }
}
