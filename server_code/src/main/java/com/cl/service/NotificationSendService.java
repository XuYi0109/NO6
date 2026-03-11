package com.cl.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.TongzhifasongjiluEntity;
import com.cl.service.JiuzhentongzhiService;
import com.cl.service.TongzhifasongjiluService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class NotificationSendService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;

    @Autowired
    private TongzhifasongjiluService tongzhifasongjiluService;

    @Transactional
    public void sendNotification(JiuzhentongzhiEntity notification) {
        TongzhifasongjiluEntity record = new TongzhifasongjiluEntity();
        record.setTongzhiid(notification.getId());
        record.setFasongshijian(new Date());
        record.setAddtime(new Date());
        
        boolean success = false;
        String errorMsg = null;
        
        try {
            success = doSendNotification(notification);
            
            if (success) {
                notification.setZhuangtai("已发送");
                record.setFasongjieguo("成功");
            } else {
                errorMsg = "发送失败：未知错误";
                handleSendFailure(notification, errorMsg);
                record.setFasongjieguo("失败");
                record.setCuowuxinxi(errorMsg);
            }
            
        } catch (Exception e) {
            errorMsg = "发送异常：" + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
            handleSendFailure(notification, errorMsg);
            record.setFasongjieguo("失败");
            record.setCuowuxinxi(errorMsg);
        }
        
        notification.setZuihoufasongshijian(new Date());
        jiuzhentongzhiService.updateById(notification);
        tongzhifasongjiluService.insert(record);
    }

    private boolean doSendNotification(JiuzhentongzhiEntity notification) {
        System.out.println("发送通知: " + notification.getTongzhibianhao() + " 到用户: " + notification.getZhanghao());
        System.out.println("通知内容: " + notification.getTongzhibeizhu());
        System.out.println("发送到手机: " + notification.getShouji());
        return true;
    }

    private void handleSendFailure(JiuzhentongzhiEntity notification, String errorMsg) {
        int retryCount = notification.getChongshicishu() != null ? notification.getChongshicishu() : 0;
        retryCount++;
        notification.setChongshicishu(retryCount);
        notification.setShibaiyuanyin(errorMsg);
        
        if (retryCount >= 3) {
            notification.setZhuangtai("发送失败");
        } else {
            notification.setZhuangtai("待发送");
        }
    }

    @Transactional
    public void retryFailedNotifications() {
        EntityWrapper<JiuzhentongzhiEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("zhuangtai", "待发送");
        wrapper.lt("chongshicishu", 3);
        List<JiuzhentongzhiEntity> notifications = jiuzhentongzhiService.selectList(wrapper);
        
        for (JiuzhentongzhiEntity notification : notifications) {
            sendNotification(notification);
        }
    }
}
