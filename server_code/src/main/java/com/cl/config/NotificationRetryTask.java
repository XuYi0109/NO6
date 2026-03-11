package com.cl.config;

import com.cl.service.NotificationSendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class NotificationRetryTask {

    @Autowired
    private NotificationSendService notificationSendService;

    @Scheduled(fixedDelay = 60000)
    public void retryFailedNotifications() {
        System.out.println("执行通知重试任务: " + new java.util.Date());
        notificationSendService.retryFailedNotifications();
    }
}
