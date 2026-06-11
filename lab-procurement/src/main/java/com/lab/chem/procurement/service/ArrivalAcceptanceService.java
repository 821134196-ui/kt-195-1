package com.lab.chem.procurement.service;

import com.lab.chem.procurement.domain.ArrivalAcceptance;
import com.lab.chem.procurement.dto.ArrivalRegistrationRequest;

import java.util.List;

public interface ArrivalAcceptanceService {

    List<ArrivalAcceptance> registerArrival(ArrivalRegistrationRequest request);

    ArrivalAcceptance inspectAndAccept(Long arrivalId, String inspectionResult, boolean isQualified);

    ArrivalAcceptance rejectArrival(Long arrivalId, String reason);
}
