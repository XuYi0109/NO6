package com.cl.task;

import com.cl.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 通知重试定时任务
 * 定时执行失败通知的重试和待发送通知的发送
 */
@Component
public class NotificationRetryTask {

    private static final Logger logger = LoggerFactory.getLogger(NotificationRetryTask.class);

    @Autowired
    private NotificationService notificationService;

    /**
     * 每5分钟执行一次重试任务
     * 检查发送失败的通知并进行重试
     */
    @Scheduled(fixedRate = 5 * 60 * 1000) // 5分钟
    public void retryFailedNotifications() {
        logger.info("定时任务：开始执行失败通知重试");
        try {
            notificationService.executeRetryTask();
        } catch (Exception e) {
            logger.error("定时任务：失败通知重试执行失败", e);
        }
    }

    /**
     * 每小时执行一次，检查并发送计划时间已到的待发送通知
     * 用于发送计划时间已到的通知（如提前一天的提醒、当天提醒）
     */
    @Scheduled(cron = "0 0 * * * ?") // 每小时执行一次
    public void sendPendingNotifications() {
        logger.info("定时任务：开始检查并发送待发送通知");
        try {
            notificationService.executePendingTask();
        } catch (Exception e) {
            logger.error("定时任务：发送待发送通知执行失败", e);
        }
    }
}
