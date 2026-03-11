package com.cl.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.NotificationService;
import com.cl.service.TongzhijiluService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 通知服务实现类
 * 负责发送各类通知并记录发送状态，包含重试机制
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    // 通知类型常量
    public static final int TYPE_BOOKING_SUCCESS = 1;      // 预约成功通知
    public static final int TYPE_ONE_DAY_BEFORE = 2;       // 就诊前一天提醒
    public static final int TYPE_ON_DAY = 3;               // 就诊当天提醒

    // 发送状态常量
    public static final int STATUS_PENDING = 0;            // 待发送
    public static final int STATUS_SUCCESS = 1;            // 发送成功
    public static final int STATUS_FAILED = 2;             // 发送失败

    // 最大重试次数
    private static final int MAX_RETRY_COUNT = 3;

    @Autowired
    private TongzhijiluService tongzhijiluService;

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    /**
     * 预约成功后立即生成并发送所有后续提醒
     * 注意：此方法在事务中执行，但通知发送是独立事务，避免影响主业务
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean sendAllNotificationsAfterBooking(YishengyuyueEntity yuyue) {
        try {
            if (yuyue == null || yuyue.getYuyueshijian() == null) {
                logger.error("预约信息不完整，无法发送通知");
                return false;
            }

            Date yuyueTime = yuyue.getYuyueshijian();
            String yuyuebianhao = yuyue.getYuyuebianhao();
            String yishengzhanghao = yuyue.getYishengzhanghao();
            String zhanghao = yuyue.getZhanghao();
            String shouji = yuyue.getShouji();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String timeStr = sdf.format(yuyueTime);

            // 1. 生成预约成功通知（立即发送）
            TongzhijiluEntity bookingSuccess = new TongzhijiluEntity();
            bookingSuccess.setYuyuebianhao(yuyuebianhao);
            bookingSuccess.setYishengzhanghao(yishengzhanghao);
            bookingSuccess.setZhanghao(zhanghao);
            bookingSuccess.setShouji(shouji);
            bookingSuccess.setTongzhileixing(TYPE_BOOKING_SUCCESS);
            bookingSuccess.setJihuafasongshijian(new Date());
            bookingSuccess.setTongzhineirong("您的预约已成功！预约时间：" + timeStr + "，医生：" + yishengzhanghao);
            bookingSuccess.setFasongzhuangtai(STATUS_PENDING);
            bookingSuccess.setChongshicishu(0);
            tongzhijiluService.insert(bookingSuccess);

            // 2. 生成就诊前一天提醒
            Calendar cal1 = Calendar.getInstance();
            cal1.setTime(yuyueTime);
            cal1.add(Calendar.DAY_OF_MONTH, -1);
            cal1.set(Calendar.HOUR_OF_DAY, 9); // 上午9点提醒
            cal1.set(Calendar.MINUTE, 0);
            cal1.set(Calendar.SECOND, 0);

            TongzhijiluEntity oneDayBefore = new TongzhijiluEntity();
            oneDayBefore.setYuyuebianhao(yuyuebianhao);
            oneDayBefore.setYishengzhanghao(yishengzhanghao);
            oneDayBefore.setZhanghao(zhanghao);
            oneDayBefore.setShouji(shouji);
            oneDayBefore.setTongzhileixing(TYPE_ONE_DAY_BEFORE);
            oneDayBefore.setJihuafasongshijian(cal1.getTime());
            oneDayBefore.setTongzhineirong("温馨提醒：您明天（" + timeStr + "）有就诊预约，请准时到达。医生：" + yishengzhanghao);
            oneDayBefore.setFasongzhuangtai(STATUS_PENDING);
            oneDayBefore.setChongshicishu(0);
            tongzhijiluService.insert(oneDayBefore);

            // 3. 生成就诊当天提醒
            Calendar cal2 = Calendar.getInstance();
            cal2.setTime(yuyueTime);
            cal2.set(Calendar.HOUR_OF_DAY, 8); // 上午8点提醒
            cal2.set(Calendar.MINUTE, 0);
            cal2.set(Calendar.SECOND, 0);

            TongzhijiluEntity onDay = new TongzhijiluEntity();
            onDay.setYuyuebianhao(yuyuebianhao);
            onDay.setYishengzhanghao(yishengzhanghao);
            onDay.setZhanghao(zhanghao);
            onDay.setShouji(shouji);
            onDay.setTongzhileixing(TYPE_ON_DAY);
            onDay.setJihuafasongshijian(cal2.getTime());
            onDay.setTongzhineirong("就诊提醒：您今天（" + timeStr + "）有就诊预约，请准时到达。医生：" + yishengzhanghao);
            onDay.setFasongzhuangtai(STATUS_PENDING);
            onDay.setChongshicishu(0);
            tongzhijiluService.insert(onDay);

            logger.info("预约成功，已生成所有通知记录。预约编号：{}，预约时间：{}", yuyuebianhao, timeStr);
            
            // 预约成功通知立即发送（独立事务）
            sendNotificationInNewTransaction(bookingSuccess);
            
            // 如果计划发送时间已到，立即发送
            if (cal1.getTime().before(new Date())) {
                sendNotificationInNewTransaction(oneDayBefore);
            }
            if (cal2.getTime().before(new Date())) {
                sendNotificationInNewTransaction(onDay);
            }
            
            return true;

        } catch (Exception e) {
            logger.error("生成通知记录时发生错误", e);
            // 通知生成失败不应影响预约成功，记录日志即可
            return false;
        }
    }

    /**
     * 在新事务中发送通知，避免影响主业务事务
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void sendNotificationInNewTransaction(TongzhijiluEntity jilu) {
        sendNotification(jilu);
    }

    /**
     * 发送单条通知
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public boolean sendNotification(TongzhijiluEntity jilu) {
        try {
            if (jilu == null || jilu.getId() == null) {
                logger.error("通知记录为空或ID为空");
                return false;
            }

            // 获取最新记录（防止脏读）
            TongzhijiluEntity latestJilu = tongzhijiluService.selectById(jilu.getId());
            if (latestJilu == null) {
                logger.error("通知记录不存在，ID：{}", jilu.getId());
                return false;
            }

            // 如果已经发送成功，不再重复发送
            if (latestJilu.getFasongzhuangtai() != null && latestJilu.getFasongzhuangtai() == STATUS_SUCCESS) {
                logger.info("通知已发送成功，跳过重复发送，ID：{}", jilu.getId());
                return true;
            }

            // 执行实际发送
            boolean sendSuccess = doSendNotification(latestJilu);

            if (sendSuccess) {
                // 发送成功
                latestJilu.setFasongzhuangtai(STATUS_SUCCESS);
                latestJilu.setShijifasongshijian(new Date());
                latestJilu.setShibaiyuanyin(null);
                logger.info("通知发送成功，ID：{}，类型：{}，手机号：{}", 
                    latestJilu.getId(), latestJilu.getTongzhileixing(), latestJilu.getShouji());
            } else {
                // 发送失败
                latestJilu.setFasongzhuangtai(STATUS_FAILED);
                latestJilu.setShibaiyuanyin("发送失败");
                // 增加重试次数
                int currentRetryCount = latestJilu.getChongshicishu() != null ? latestJilu.getChongshicishu() : 0;
                latestJilu.setChongshicishu(currentRetryCount + 1);
                logger.warn("通知发送失败，ID：{}，类型：{}，手机号：{}，重试次数：{}", 
                    latestJilu.getId(), latestJilu.getTongzhileixing(), latestJilu.getShouji(), latestJilu.getChongshicishu());
            }

            tongzhijiluService.updateById(latestJilu);
            return sendSuccess;

        } catch (Exception e) {
            logger.error("发送通知时发生错误，ID：" + (jilu != null ? jilu.getId() : "null"), e);
            
            // 更新失败状态
            if (jilu != null && jilu.getId() != null) {
                try {
                    TongzhijiluEntity latestJilu = tongzhijiluService.selectById(jilu.getId());
                    if (latestJilu != null) {
                        latestJilu.setFasongzhuangtai(STATUS_FAILED);
                        latestJilu.setShibaiyuanyin("系统异常：" + e.getMessage());
                        int currentRetryCount = latestJilu.getChongshicishu() != null ? latestJilu.getChongshicishu() : 0;
                        latestJilu.setChongshicishu(currentRetryCount + 1);
                        tongzhijiluService.updateById(latestJilu);
                    }
                } catch (Exception ex) {
                    logger.error("更新失败状态时发生错误", ex);
                }
            }
            return false;
        }
    }

    /**
     * 实际执行通知发送（模拟实现，实际项目中应调用短信/推送接口）
     */
    private boolean doSendNotification(TongzhijiluEntity jilu) {
        try {
            // 模拟发送延迟
            Thread.sleep(100);
            
            // 这里应该调用实际的短信发送接口或推送服务
            // 例如：调用阿里云短信服务、腾讯云短信服务等
            
            // 模拟发送逻辑：手机号不为空则发送成功
            if (jilu.getShouji() != null && !jilu.getShouji().trim().isEmpty()) {
                // 同时保存到就诊通知表（兼容原有功能）
                saveToJiuzhentongzhi(jilu);
                return true;
            }
            
            return false;
        } catch (Exception e) {
            logger.error("执行通知发送时发生错误", e);
            return false;
        }
    }

    /**
     * 保存到就诊通知表（兼容原有功能）
     * 使用独立事务，失败不影响主通知发送
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveToJiuzhentongzhi(TongzhijiluEntity jilu) {
        try {
            JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
            tongzhi.setTongzhibianhao("TZ" + System.currentTimeMillis());
            tongzhi.setYishengzhanghao(jilu.getYishengzhanghao());
            tongzhi.setDianhua(jilu.getShouji());
            tongzhi.setJiuzhenshijian(jilu.getJihuafasongshijian());
            tongzhi.setTongzhishijian(new Date());
            tongzhi.setZhanghao(jilu.getZhanghao());
            tongzhi.setShouji(jilu.getShouji());
            tongzhi.setTongzhibeizhu(jilu.getTongzhineirong());
            jiuzhentongzhiService.insert(tongzhi);
        } catch (Exception e) {
            logger.error("保存到就诊通知表时发生错误", e);
            // 抛出异常让事务回滚，但不影响主通知发送
            throw e;
        }
    }

    /**
     * 重新发送失败的通知
     * 重置重试次数为0，让手动重发有完整的重试机会
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resendNotification(Long id) {
        TongzhijiluEntity jilu = tongzhijiluService.selectById(id);
        if (jilu == null) {
            logger.error("通知记录不存在，ID：{}", id);
            return false;
        }

        // 重置状态为待发送，并重置重试次数
        jilu.setFasongzhuangtai(STATUS_PENDING);
        jilu.setShibaiyuanyin(null);
        jilu.setChongshicishu(0); // 重置重试次数为0
        tongzhijiluService.updateById(jilu);

        // 在新事务中发送
        return sendNotificationInNewTransactionWithResult(jilu);
    }

    /**
     * 在新事务中发送通知并返回结果
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public boolean sendNotificationInNewTransactionWithResult(TongzhijiluEntity jilu) {
        return sendNotification(jilu);
    }

    /**
     * 批量重新发送失败的通知
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchResendNotifications(List<Long> ids) {
        int successCount = 0;
        for (Long id : ids) {
            if (resendNotification(id)) {
                successCount++;
            }
        }
        logger.info("批量重发完成，成功：{}，总数：{}", successCount, ids.size());
        return successCount;
    }

    /**
     * 获取待重试的通知列表（发送失败且未超过最大重试次数）
     */
    @Override
    public List<TongzhijiluEntity> getPendingRetryNotifications() {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", STATUS_FAILED)
               .lt("chongshicishu", MAX_RETRY_COUNT)
               .orderBy("addtime", true);
        return tongzhijiluService.selectList(wrapper);
    }

    /**
     * 获取计划时间已到的待发送通知列表
     */
    @Override
    public List<TongzhijiluEntity> getPendingSendNotifications() {
        EntityWrapper<TongzhijiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", STATUS_PENDING)
               .le("jihuafasongshijian", new Date()) // 计划发送时间已到
               .orderBy("jihuafasongshijian", true);
        return tongzhijiluService.selectList(wrapper);
    }

    /**
     * 执行重试任务（处理发送失败的通知）
     */
    @Override
    public void executeRetryTask() {
        logger.info("开始执行失败通知重试任务");
        
        List<TongzhijiluEntity> pendingList = getPendingRetryNotifications();
        logger.info("待重试通知数量：{}", pendingList.size());

        int successCount = 0;
        for (TongzhijiluEntity jilu : pendingList) {
            try {
                if (sendNotificationInNewTransactionWithResult(jilu)) {
                    successCount++;
                }
            } catch (Exception e) {
                logger.error("重试发送通知时发生错误，ID：{}", jilu.getId(), e);
            }
        }

        logger.info("失败通知重试任务完成，成功：{}，总数：{}", successCount, pendingList.size());
    }

    /**
     * 执行待发送任务（处理计划时间已到的待发送通知）
     */
    @Override
    public void executePendingTask() {
        logger.info("开始执行待发送通知任务");
        
        List<TongzhijiluEntity> pendingList = getPendingSendNotifications();
        logger.info("计划时间已到的待发送通知数量：{}", pendingList.size());

        int successCount = 0;
        for (TongzhijiluEntity jilu : pendingList) {
            try {
                if (sendNotificationInNewTransactionWithResult(jilu)) {
                    successCount++;
                }
            } catch (Exception e) {
                logger.error("发送待发送通知时发生错误，ID：{}", jilu.getId(), e);
            }
        }

        logger.info("待发送通知任务完成，成功：{}，总数：{}", successCount, pendingList.size());
    }
}
