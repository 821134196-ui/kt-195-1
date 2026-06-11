package com.lab.chem.inventory.job;

import com.lab.chem.inventory.service.BatchExpiryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BatchExpiryJob {

    private final BatchExpiryService batchExpiryService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void checkExpiry() {
        log.info("开始执行批次效期检查定时任务...");
        int locked = batchExpiryService.checkAndLockExpiredBatches();
        log.info("已锁定过期批次数量: {}", locked);
        int expiring = batchExpiryService.markExpiringSoon();
        log.info("已标记即将过期批次数量: {}", expiring);
        log.info("批次效期检查定时任务执行完毕");
    }
}
