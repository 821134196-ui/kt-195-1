package com.lab.chem.requisition.statemachine;

import com.lab.chem.common.enums.DualPersonEvent;
import com.lab.chem.common.enums.DualPersonState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.guard.Guard;

import java.util.EnumSet;

@Slf4j
@Configuration
@EnableStateMachineFactory
public class DualPersonStateMachineConfig extends EnumStateMachineConfigurerAdapter<DualPersonState, DualPersonEvent> {

    @Override
    public void configure(StateMachineStateConfigurer<DualPersonState, DualPersonEvent> states) throws Exception {
        states
            .withStates()
            .initial(DualPersonState.INIT)
            .states(EnumSet.allOf(DualPersonState.class))
            .end(DualPersonState.COMPLETED)
            .end(DualPersonState.EXPIRED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<DualPersonState, DualPersonEvent> transitions) throws Exception {
        transitions
            .withExternal()
            .source(DualPersonState.INIT).target(DualPersonState.FIRST_PERSON_VERIFIED)
            .event(DualPersonEvent.FIRST_VERIFY)
            .action(context -> {
                Long orderId = getOrderId(context);
                String personId = getHeader(context, "personId");
                String personName = getHeader(context, "personName");
                log.info("双人验证-第一人验证通过: orderId={}, personId={}, personName={}", orderId, personId, personName);
            })
            .and()

            .withExternal()
            .source(DualPersonState.FIRST_PERSON_VERIFIED).target(DualPersonState.SECOND_PERSON_VERIFIED)
            .event(DualPersonEvent.SECOND_VERIFY)
            .guard(differentPersonGuard())
            .action(context -> {
                Long orderId = getOrderId(context);
                String personId = getHeader(context, "personId");
                String personName = getHeader(context, "personName");
                log.info("双人验证-第二人验证通过: orderId={}, personId={}, personName={}", orderId, personId, personName);
            })
            .and()

            .withExternal()
            .source(DualPersonState.SECOND_PERSON_VERIFIED).target(DualPersonState.UNLOCKED)
            .event(DualPersonEvent.UNLOCK)
            .action(context -> {
                Long orderId = getOrderId(context);
                log.info("双人验证-解锁领取: orderId={}", orderId);
            })
            .and()

            .withExternal()
            .source(DualPersonState.UNLOCKED).target(DualPersonState.COMPLETED)
            .event(DualPersonEvent.COMPLETE)
            .action(context -> {
                Long orderId = getOrderId(context);
                log.info("双人验证-流程完成: orderId={}", orderId);
            })
            .and()

            .withExternal()
            .source(DualPersonState.INIT).target(DualPersonState.EXPIRED)
            .event(DualPersonEvent.EXPIRE)
            .action(context -> log.info("双人验证-已过期: orderId={}", getOrderId(context)))
            .and()

            .withExternal()
            .source(DualPersonState.FIRST_PERSON_VERIFIED).target(DualPersonState.EXPIRED)
            .event(DualPersonEvent.EXPIRE)
            .action(context -> log.info("双人验证-已过期: orderId={}", getOrderId(context)))
            .and()

            .withExternal()
            .source(DualPersonState.SECOND_PERSON_VERIFIED).target(DualPersonState.EXPIRED)
            .event(DualPersonEvent.EXPIRE)
            .action(context -> log.info("双人验证-已过期: orderId={}", getOrderId(context)))
            .and()

            .withExternal()
            .source(DualPersonState.UNLOCKED).target(DualPersonState.EXPIRED)
            .event(DualPersonEvent.EXPIRE)
            .action(context -> log.info("双人验证-已过期: orderId={}", getOrderId(context)))
            .and()

            .withExternal()
            .source(DualPersonState.EXPIRED).target(DualPersonState.INIT)
            .event(DualPersonEvent.RESET)
            .action(context -> log.info("双人验证-重置: orderId={}", getOrderId(context)));
    }

    private Guard<DualPersonState, DualPersonEvent> differentPersonGuard() {
        return context -> {
            String firstPersonId = getHeader(context, "firstPersonId");
            String secondPersonId = getHeader(context, "personId");
            if (firstPersonId != null && firstPersonId.equals(secondPersonId)) {
                log.warn("双人验证-第二人与第一人相同: firstPersonId={}, secondPersonId={}", firstPersonId, secondPersonId);
                return false;
            }
            return true;
        };
    }

    private Long getOrderId(org.springframework.statemachine.StateContext<DualPersonState, DualPersonEvent> context) {
        Object val = context.getMessageHeader("orderId");
        return val != null ? (Long) val : null;
    }

    private String getHeader(org.springframework.statemachine.StateContext<DualPersonState, DualPersonEvent> context, String key) {
        Object val = context.getMessageHeader(key);
        return val != null ? val.toString() : null;
    }
}
