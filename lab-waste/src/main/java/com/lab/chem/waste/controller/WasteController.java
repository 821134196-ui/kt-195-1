package com.lab.chem.waste.controller;

import com.lab.chem.common.domain.PageQuery;
import com.lab.chem.common.domain.PageResult;
import com.lab.chem.common.domain.R;
import com.lab.chem.common.enums.HazardLevel;
import com.lab.chem.common.enums.WasteStatus;
import com.lab.chem.common.enums.WasteType;
import com.lab.chem.waste.domain.WasteDisposalOrder;
import com.lab.chem.waste.domain.WasteRecord;
import com.lab.chem.waste.service.WasteService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/waste")
@RequiredArgsConstructor
public class WasteController {

    private final WasteService wasteService;

    @PostMapping("/records")
    public R<WasteRecord> registerWaste(@RequestBody WasteRecord record) {
        return R.ok(wasteService.registerWaste(record));
    }

    @GetMapping("/records/{id}")
    public R<WasteRecord> getWasteRecord(@PathVariable Long id) {
        return R.ok(wasteService.getWasteRecord(id));
    }

    @GetMapping("/records/search")
    public R<PageResult<WasteRecord>> searchWasteRecords(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) WasteType wasteType,
            @RequestParam(required = false) WasteStatus status,
            @RequestParam(required = false) HazardLevel hazardLevel,
            PageQuery pageQuery) {
        return R.ok(wasteService.searchWasteRecords(keyword, wasteType, status, hazardLevel, pageQuery));
    }

    @PutMapping("/records/{id}/submit-for-disposal")
    public R<WasteRecord> submitForDisposal(@PathVariable Long id) {
        return R.ok(wasteService.submitForDisposal(id));
    }

    @PostMapping("/disposal-orders")
    public R<WasteDisposalOrder> createDisposalOrder(@RequestBody DisposalOrderRequest request) {
        return R.ok(wasteService.createDisposalOrder(
                request.disposalCompanyId(), request.disposalCompanyName(),
                request.wasteRecordIds(), request.totalWeight(),
                request.pickupDate(), request.transportVehicle(),
                request.transportDriver()));
    }

    @GetMapping("/disposal-orders/{id}")
    public R<WasteDisposalOrder> getDisposalOrder(@PathVariable Long id) {
        return R.ok(wasteService.getDisposalOrder(id));
    }

    @GetMapping("/disposal-orders/search")
    public R<PageResult<WasteDisposalOrder>> searchDisposalOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) WasteStatus status,
            PageQuery pageQuery) {
        return R.ok(wasteService.searchDisposalOrders(keyword, status, pageQuery));
    }

    @PutMapping("/disposal-orders/{id}/start-transit")
    public R<WasteDisposalOrder> startTransit(@PathVariable Long id) {
        return R.ok(wasteService.startTransit(id));
    }

    @PutMapping("/disposal-orders/{id}/confirm")
    public R<WasteDisposalOrder> confirmDisposal(@PathVariable Long id,
                                                  @RequestParam @NotNull String certificateNo) {
        return R.ok(wasteService.confirmDisposal(id, certificateNo));
    }

    public record DisposalOrderRequest(
            Long disposalCompanyId,
            String disposalCompanyName,
            List<Long> wasteRecordIds,
            BigDecimal totalWeight,
            LocalDate pickupDate,
            String transportVehicle,
            String transportDriver
    ) {}
}
