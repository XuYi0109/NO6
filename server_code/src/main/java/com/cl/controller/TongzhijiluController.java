package com.cl.controller;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

import com.cl.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;

import com.cl.entity.TongzhijiluEntity;
import com.cl.entity.view.TongzhijiluView;

import com.cl.service.TongzhijiluService;
import com.cl.service.NotificationService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.MapUtils;
import com.cl.utils.CommonUtil;

/**
 * 通知发送记录
 * 后端接口
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
@RestController
@RequestMapping("/tongzhijilu")
public class TongzhijiluController {
    @Autowired
    private TongzhijiluService tongzhijiluService;
    
    @Autowired
    private NotificationService notificationService;

    /**
     * 后台列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu,
                  HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();

        // 按发送状态筛选
        if (tongzhijilu.getFasongzhuangtai() != null) {
            ew.eq("fasongzhuangtai", tongzhijilu.getFasongzhuangtai());
        }
        
        // 按通知类型筛选
        if (tongzhijilu.getTongzhileixing() != null) {
            ew.eq("tongzhileixing", tongzhijilu.getTongzhileixing());
        }
        
        // 按预约编号模糊查询
        if (StringUtils.isNotBlank(tongzhijilu.getYuyuebianhao())) {
            ew.like("yuyuebianhao", tongzhijilu.getYuyuebianhao());
        }
        
        // 按用户账号模糊查询
        if (StringUtils.isNotBlank(tongzhijilu.getZhanghao())) {
            ew.like("zhanghao", tongzhijilu.getZhanghao());
        }
        
        // 按手机号模糊查询
        if (StringUtils.isNotBlank(tongzhijilu.getShouji())) {
            ew.like("shouji", tongzhijilu.getShouji());
        }

        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 前端列表
     */
    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, TongzhijiluEntity tongzhijilu,
                  HttpServletRequest request){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();

        PageUtils page = tongzhijiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhijilu), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表
     */
    @RequestMapping("/lists")
    public R list(TongzhijiluEntity tongzhijilu){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.allEq(MPUtil.allEQMapPre(tongzhijilu, "tongzhijilu"));
        return R.ok().put("data", tongzhijiluService.selectListView(ew));
    }

    /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(TongzhijiluEntity tongzhijilu){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.allEq(MPUtil.allEQMapPre(tongzhijilu, "tongzhijilu"));
        TongzhijiluView tongzhijiluView = tongzhijiluService.selectView(ew);
        return R.ok("查询通知发送记录成功").put("data", tongzhijiluView);
    }

    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        tongzhijilu = tongzhijiluService.selectView(new EntityWrapper<TongzhijiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhijilu);
    }

    /**
     * 前端详情
     */
    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TongzhijiluEntity tongzhijilu = tongzhijiluService.selectById(id);
        tongzhijilu = tongzhijiluService.selectView(new EntityWrapper<TongzhijiluEntity>().eq("id", id));
        return R.ok().put("data", tongzhijilu);
    }

    /**
     * 后端保存
     */
    @RequestMapping("/save")
    @SysLog("新增通知发送记录")
    public R save(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
        tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }

    /**
     * 前端保存
     */
    @SysLog("新增通知发送记录")
    @RequestMapping("/add")
    public R add(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
        tongzhijiluService.insert(tongzhijilu);
        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知发送记录")
    public R update(@RequestBody TongzhijiluEntity tongzhijilu, HttpServletRequest request){
        tongzhijiluService.updateById(tongzhijilu);
        return R.ok();
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @SysLog("删除通知发送记录")
    public R delete(@RequestBody Long[] ids){
        tongzhijiluService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    /**
     * 重新发送通知
     */
    @RequestMapping("/resend/{id}")
    @SysLog("重新发送通知")
    public R resend(@PathVariable("id") Long id){
        boolean success = notificationService.resendNotification(id);
        if (success) {
            return R.ok("通知重新发送成功");
        } else {
            return R.error("通知重新发送失败");
        }
    }

    /**
     * 批量重新发送通知
     */
    @RequestMapping("/batchResend")
    @SysLog("批量重新发送通知")
    public R batchResend(@RequestBody Long[] ids){
        int successCount = notificationService.batchResendNotifications(Arrays.asList(ids));
        return R.ok("批量重发完成，成功：" + successCount + "条，总数：" + ids.length + "条");
    }

    /**
     * 获取发送失败的通知列表
     */
    @RequestMapping("/failedList")
    public R failedList(@RequestParam Map<String, Object> params){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.eq("fasongzhuangtai", 2); // 发送失败
        ew.orderBy("chongshicishu", true);
        ew.orderBy("addtime", false);

        PageUtils page = tongzhijiluService.queryPage(params, ew);
        return R.ok().put("data", page);
    }

    /**
     * 获取待发送的通知列表
     */
    @RequestMapping("/pendingList")
    public R pendingList(@RequestParam Map<String, Object> params){
        EntityWrapper<TongzhijiluEntity> ew = new EntityWrapper<TongzhijiluEntity>();
        ew.eq("fasongzhuangtai", 0); // 待发送
        ew.orderBy("jihuafasongshijian", true);

        PageUtils page = tongzhijiluService.queryPage(params, ew);
        return R.ok().put("data", page);
    }

    /**
     * 获取通知统计信息
     */
    @RequestMapping("/statistics")
    public R statistics(){
        Map<String, Object> result = new HashMap<>();
        
        // 总记录数
        int total = tongzhijiluService.selectCount(null);
        result.put("total", total);
        
        // 待发送数量
        EntityWrapper<TongzhijiluEntity> pendingWrapper = new EntityWrapper<>();
        pendingWrapper.eq("fasongzhuangtai", 0);
        int pendingCount = tongzhijiluService.selectCount(pendingWrapper);
        result.put("pendingCount", pendingCount);
        
        // 发送成功数量
        EntityWrapper<TongzhijiluEntity> successWrapper = new EntityWrapper<>();
        successWrapper.eq("fasongzhuangtai", 1);
        int successCount = tongzhijiluService.selectCount(successWrapper);
        result.put("successCount", successCount);
        
        // 发送失败数量
        EntityWrapper<TongzhijiluEntity> failedWrapper = new EntityWrapper<>();
        failedWrapper.eq("fasongzhuangtai", 2);
        int failedCount = tongzhijiluService.selectCount(failedWrapper);
        result.put("failedCount", failedCount);
        
        // 需要重试的数量（失败且未超过最大重试次数）
        EntityWrapper<TongzhijiluEntity> retryWrapper = new EntityWrapper<>();
        retryWrapper.eq("fasongzhuangtai", 2);
        retryWrapper.lt("chongshicishu", 3);
        int retryCount = tongzhijiluService.selectCount(retryWrapper);
        result.put("retryCount", retryCount);
        
        return R.ok().put("data", result);
    }

    /**
     * 手动触发重试任务
     */
    @RequestMapping("/executeRetry")
    @SysLog("手动执行通知重试任务")
    public R executeRetry(){
        notificationService.executeRetryTask();
        return R.ok("重试任务已执行");
    }
}
