package com.lab.chem.requisition.service.impl;

import com.lab.chem.common.enums.DualPersonEvent;
import com.lab.chem.common.enums.DualPersonState;
import com.lab.chem.common.exception.BusinessException;
import com.lab.chem.requisition.domain.DualPersonVerification;
import com.lab.chem.requisition.domain.RequisitionOrder;
import com.lab.chem.requisition.repository.DualPersonVerificationRepository;
import com.lab.chem.requisition.repository.RequisitionOrderRepository;
import com.lab.chem.requisition.service.DualPersonLockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class DualPersonLockServiceImpl implements DualPersonLockService {

    private static final int VERIFICATION_TIMEOUT_MINUTES = 30;

    private final DualPersonVerificationRepository verificationRepository;
    private final RequisitionOrderRepository orderRepository;
    private final StateMachineFactory<DualPersonState, DualPersonEvent> stateMachineFactory;

    @Override
    @Transactional
    public DualPersonVerification initDualPersonVerification(Long orderId) {
        RequisitionOrder order = findOrder(orderId);
        if (!order.isRequiresDualPerson()) {
            throw new BusinessException("该领用单不需要双人验证");
        }

        verificationRepository.findByOrderId(orderId).ifPresent(v -> {
            throw new BusinessException("该领用单已存在双人验证记录");
        });

        DualPersonVerification verification = new DualPersonVerification();
        verification.setOrderId(orderId);
        verification.setState(DualPersonState.INIT);
        verification.setExpiresAt(LocalDateTime.now().plusMinutes(VERIFICATION_TIMEOUT_MINUTES));
        verification = verificationRepository.save(verification);

        order.setDualPersonState(DualPersonState.INIT);
        orderRepository.save(order);

        log.info("双人验证初始化: orderId={}, expiresAt={}", orderId, verification.getExpiresAt());
        return verification;
    }

    @Override
    @Transactional
    public DualPersonVerification firstPersonVerify(Long orderId, String personId, String personName) {
        DualPersonVerification verification = findVerification(orderId);
        validateNotExpired(verification);

        if (verification.getState() != DualPersonState.INIT) {
            throw new BusinessException("当前状态不允许第一人验证: " + verification.getState());
        }

        sendEvent(verification, DualPersonEvent.FIRST_VERIFY, personId, personName, null);

        verification.setFirstPersonId(personId);
        verification.setFirstPersonName(personName);
        verification.setFirstVerifiedAt(LocalDateTime.now());
        verification.setState(DualPersonState.FIRST_PERSON_VERIFIED);
        verification = verificationRepository.save(verification);

        updateOrderDualPersonState(orderId, DualPersonState.FIRST_PERSON_VERIFIED);

        log.info("第一人验证完成: orderId={}, personId={}", orderId, personId);
        return verification;
    }

    @Override
    @Transactional
    public DualPersonVerification secondPersonVerify(Long orderId, String personId, String personName) {
        DualPersonVerification verification = findVerification(orderId);
        validateNotExpired(verification);

        if (verification.getState() != DualPersonState.FIRST_PERSON_VERIFIED) {
            throw new BusinessException("当前状态不允许第二人验证: " + verification.getState());
        }

        if (personId.equals(verification.getFirstPersonId())) {
            throw new BusinessException("第二人不能与第一人为同一人");
        }

        sendEvent(verification, DualPersonEvent.SECOND_VERIFY, personId, personName, verification.getFirstPersonId());

        verification.setSecondPersonId(personId);
        verification.setSecondPersonName(personName);
        verification.setSecondVerifiedAt(LocalDateTime.now());
        verification.setState(DualPersonState.SECOND_PERSON_VERIFIED);
        verification = verificationRepository.save(verification);

        updateOrderDualPersonState(orderId, DualPersonState.SECOND_PERSON_VERIFIED);

        log.info("第二人验证完成: orderId={}, personId={}", orderId, personId);
        return verification;
    }

    @Override
    @Transactional
    public DualPersonVerification unlockForPickup(Long orderId) {
        DualPersonVerification verification = findVerification(orderId);
        validateNotExpired(verification);

        if (verification.getState() != DualPersonState.SECOND_PERSON_VERIFIED) {
            throw new BusinessException("当前状态不允许解锁: " + verification.getState());
        }

        sendEvent(verification, DualPersonEvent.UNLOCK, null, null, null);

        verification.setState(DualPersonState.UNLOCKED);
        verification = verificationRepository.save(verification);

        updateOrderDualPersonState(orderId, DualPersonState.UNLOCKED);

        log.info("双人验证解锁: orderId={}", orderId);
        return verification;
    }

    @Override
    @Transactional
    public DualPersonVerification completeDualPerson(Long orderId) {
        DualPersonVerification verification = findVerification(orderId);

        if (verification.getState() != DualPersonState.UNLOCKED) {
            throw new BusinessException("当前状态不允许完成: " + verification.getState());
        }

        sendEvent(verification, DualPersonEvent.COMPLETE, null, null, null);

        verification.setState(DualPersonState.COMPLETED);
        verification = verificationRepository.save(verification);

        updateOrderDualPersonState(orderId, DualPersonState.COMPLETED);

        log.info("双人验证完成: orderId={}", orderId);
        return verification;
    }

    @Override
    @Transactional
    public DualPersonVerification expireVerification(Long orderId) {
        DualPersonVerification verification = findVerification(orderId);

        if (verification.getState() == DualPersonState.COMPLETED || verification.getState() == DualPersonState.EXPIRED) {
            throw new BusinessException("当前状态不允许过期操作: " + verification.getState());
        }

        sendEvent(verification, DualPersonEvent.EXPIRE, null, null, null);

        verification.setState(DualPersonState.EXPIRED);
        verification = verificationRepository.save(verification);

        updateOrderDualPersonState(orderId, DualPersonState.EXPIRED);

        log.info("双人验证已过期: orderId={}", orderId);
        return verification;
    }

    private void sendEvent(DualPersonVerification verification, DualPersonEvent event,
                           String personId, String personName, String firstPersonId) {
        StateMachine<DualPersonState, DualPersonEvent> sm = stateMachineFactory.getStateMachine(
                String.valueOf(verification.getOrderId()));
        sm.stop();
        sm.getStateMachineAccessor().doWithAllRegions(sma -> {
            sma.resetStateMachine(new DefaultStateMachineContext<>(
                    verification.getState(), null, null, null));
        });
        sm.start();

        MessageBuilder<DualPersonEvent> msgBuilder = MessageBuilder
                .withPayload(event)
                .setHeader("orderId", verification.getOrderId());
        if (personId != null) {
            msgBuilder.setHeader("personId", personId);
        }
        if (personName != null) {
            msgBuilder.setHeader("personName", personName);
        }
        if (firstPersonId != null) {
            msgBuilder.setHeader("firstPersonId", firstPersonId);
        }

        boolean accepted = sm.sendEvent(msgBuilder.build());
        if (!accepted) {
            log.warn("状态机事件被拒绝: orderId={}, event={}, currentState={}",
                    verification.getOrderId(), event, verification.getState());
        }
        sm.stop();
    }

    private DualPersonVerification findVerification(Long orderId) {
        return verificationRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BusinessException("双人验证记录不存在: orderId=" + orderId));
    }

    private RequisitionOrder findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("领用单不存在: " + orderId));
    }

    private void validateNotExpired(DualPersonVerification verification) {
        if (verification.getState() == DualPersonState.EXPIRED) {
            throw new BusinessException("双人验证已过期");
        }
        if (verification.getExpiresAt() != null && LocalDateTime.now().isAfter(verification.getExpiresAt())) {
            verification.setState(DualPersonState.EXPIRED);
            verificationRepository.save(verification);
            updateOrderDualPersonState(verification.getOrderId(), DualPersonState.EXPIRED);
            throw new BusinessException("双人验证已过期，请重新发起");
        }
    }

    private void updateOrderDualPersonState(Long orderId, DualPersonState state) {
        RequisitionOrder order = findOrder(orderId);
        order.setDualPersonState(state);
        orderRepository.save(order);
    }
}
