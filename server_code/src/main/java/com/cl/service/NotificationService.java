package com.cl.service;

import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.TongzhijiluEntity;
import java.util.List;

/**
 * 通知服务接口
 * 负责发送各类通知并记录发送状态
 */
public interface NotificationService {

    /**
     * 预约成功后立即生成并发送所有后续提醒
     * @param yuyue 预约实体
     * @return 是否成功
     */
    boolean sendAllNotificationsAfterBooking(YishengyuyueEntity yuyue);

    /**
     * 发送单条通知
     * @param jilu 通知记录
     * @return 是否发送成功
     */
    boolean sendNotification(TongzhijiluEntity jilu);

    /**
     * 重新发送失败的通知
     * @param id 通知记录ID
     * @return 是否发送成功
     */
    boolean resendNotification(Long id);

    /**
     * 批量重新发送失败的通知
     * @param ids 通知记录ID列表
     * @return 成功发送的数量
     */
    int batchResendNotifications(List<Long> ids);

    /**
     * 获取待重试的通知列表（用于定时任务）
     * @return 待重试的通知记录列表
     */
    List<TongzhijiluEntity> getPendingRetryNotifications();

    /**
     * 获取计划时间已到的待发送通知列表（用于定时任务）
     * @return 待发送的通知记录列表
     */
    List<TongzhijiluEntity> getPendingSendNotifications();

    /**
     * 执行重试任务（处理发送失败的通知）
     */
    void executeRetryTask();

    /**
     * 执行待发送任务（处理计划时间已到的待发送通知）
     */
    void executePendingTask();
}
