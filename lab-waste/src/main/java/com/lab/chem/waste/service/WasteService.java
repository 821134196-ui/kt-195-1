package com.lab.chem.waste.service;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.enums.WasteStatus;
import com.lab.chem.common.enums.WasteType;
import com.lab.chem.waste.domain.WasteDisposalOrder;
import com.lab.chem.waste.domain.WasteRecord;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface WasteService {

    WasteRecord registerWaste(WasteRecord record);

    WasteRecord submitForDisposal(Long recordId);

    WasteDisposalOrder createDisposalOrder(Long disposalCompanyId, String disposalCompanyName,
                                           java.util.List<Long> wasteRecordIds,
                                           BigDecimal totalWeight, LocalDate pickupDate,
                                           String transportVehicle, String transportDriver);

    WasteDisposalOrder startTransit(Long orderId);

    WasteDisposalOrder confirmDisposal(Long orderId, String certificateNo);

    WasteRecord getWasteRecord(Long id);

    PageResult<WasteRecord> getWasteRecords(PageQuery pageQuery);

    PageResult<WasteRecord> searchWasteRecords(String keyword, WasteType wasteType,
                                                WasteStatus status, HazardLevel hazardLevel,
                                                PageQuery pageQuery);

    WasteDisposalOrder getDisposalOrder(Long id);

    PageResult<WasteDisposalOrder> getDisposalOrders(PageQuery pageQuery);

    PageResult<WasteDisposalOrder> searchDisposalOrders(String keyword, WasteStatus status,
                                                        PageQuery pageQuery);
}
