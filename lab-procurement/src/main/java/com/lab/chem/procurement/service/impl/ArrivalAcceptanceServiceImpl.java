package com.lab.chem.procurement.service.impl;

import com.lab.chem.common.enums.ProcurementStatus;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.procurement.domain.ArrivalAcceptance;
import com.lab.chem.procurement.domain.InquiryOrder;
import com.lab.chem.procurement.dto.ArrivalRegistrationRequest;
import com.lab.chem.procurement.repository.ArrivalAcceptanceRepository;
import com.lab.chem.procurement.repository.InquiryOrderRepository;
import com.lab.chem.procurement.service.ArrivalAcceptanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArrivalAcceptanceServiceImpl implements ArrivalAcceptanceService {

    private final ArrivalAcceptanceRepository arrivalRepository;
    private final InquiryOrderRepository inquiryOrderRepository;

    @Override
    @Transactional
    public List<ArrivalAcceptance> registerArrival(ArrivalRegistrationRequest request) {
        InquiryOrder order = inquiryOrderRepository.findById(request.getInquiryOrderId())
                .filter(o -> !o.getDeleted())
                .orElseThrow(() -> new BusinessException("询价单不存在: " + request.getInquiryOrderId()));

        if (order.getStatus() != ProcurementStatus.ORDERED) {
            throw new BusinessException("仅ORDERED状态的询价单可登记到货");
        }

        LocalDateTime arrivedAt = request.getArrivedAt() != null ? request.getArrivedAt() : LocalDateTime.now();
        List<ArrivalAcceptance> arrivals = new ArrayList<>();

        for (ArrivalRegistrationRequest.ArrivalItem item : request.getItems()) {
            ArrivalAcceptance arrival = new ArrivalAcceptance();
            arrival.setInquiryOrderId(order.getId());
            arrival.setInquiryItemId(item.getInquiryItemId());
            arrival.setMaterialId(item.getMaterialId());
            arrival.setBatchNo(item.getBatchNo());
            arrival.setQuantity(item.getQuantity());
            arrival.setUnit(item.getUnit());
            arrival.setArrivedAt(arrivedAt);
            arrival.setAcceptedBy(request.getAcceptedBy());
            arrival.setQualified(false);
            arrival.setNotes(request.getNotes());
            arrivals.add(arrivalRepository.save(arrival));
        }

        order.setStatus(ProcurementStatus.DELIVERED);
        inquiryOrderRepository.save(order);

        return arrivals;
    }

    @Override
    @Transactional
    public ArrivalAcceptance inspectAndAccept(Long arrivalId, String inspectionResult, boolean isQualified) {
        ArrivalAcceptance arrival = arrivalRepository.findById(arrivalId)
                .orElseThrow(() -> new BusinessException("到货记录不存在: " + arrivalId));

        arrival.setInspectionResult(inspectionResult);
        arrival.setQualified(isQualified);

        if (isQualified) {
            log.info("到货验收合格，触发入库联动 - 物料ID: {}, 批次号: {}, 数量: {}",
                    arrival.getMaterialId(), arrival.getBatchNo(), arrival.getQuantity());
            InquiryOrder order = inquiryOrderRepository.findById(arrival.getInquiryOrderId())
                    .orElseThrow(() -> new BusinessException("关联询价单不存在"));
            order.setStatus(ProcurementStatus.ACCEPTED);
            inquiryOrderRepository.save(order);
        }

        return arrivalRepository.save(arrival);
    }

    @Override
    @Transactional
    public ArrivalAcceptance rejectArrival(Long arrivalId, String reason) {
        ArrivalAcceptance arrival = arrivalRepository.findById(arrivalId)
                .orElseThrow(() -> new BusinessException("到货记录不存在: " + arrivalId));

        arrival.setQualified(false);
        arrival.setInspectionResult("不合格-退货: " + reason);
        return arrivalRepository.save(arrival);
    }
}
