package com.lab.chem.requisition.service;

import com.lab.chem.requisition.domain.DualPersonVerification;

public interface DualPersonLockService {

    DualPersonVerification initDualPersonVerification(Long orderId);

    DualPersonVerification firstPersonVerify(Long orderId, String personId, String personName);

    DualPersonVerification secondPersonVerify(Long orderId, String personId, String personName);

    DualPersonVerification unlockForPickup(Long orderId);

    DualPersonVerification completeDualPerson(Long orderId);

    DualPersonVerification expireVerification(Long orderId);
}
