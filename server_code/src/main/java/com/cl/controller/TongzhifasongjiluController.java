package com.cl.controller;

import java.util.*;
import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;
import com.cl.annotation.SysLog;

import com.cl.entity.TongzhifasongjiluEntity;
import com.cl.service.TongzhifasongjiluService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;

@RestController
@RequestMapping("/tongzhifasongjilu")
public class TongzhifasongjiluController {
    @Autowired
    private TongzhifasongjiluService tongzhifasongjiluService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TongzhifasongjiluEntity tongzhifasongjilu,
                    HttpServletRequest request){
        EntityWrapper<TongzhifasongjiluEntity> ew = new EntityWrapper<TongzhifasongjiluEntity>();
        PageUtils page = tongzhifasongjiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhifasongjilu), params), params));
        return R.ok().put("data", page);
    }

	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TongzhifasongjiluEntity tongzhifasongjilu,
		HttpServletRequest request){
        EntityWrapper<TongzhifasongjiluEntity> ew = new EntityWrapper<TongzhifasongjiluEntity>();
		PageUtils page = tongzhifasongjiluService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tongzhifasongjilu), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TongzhifasongjiluEntity tongzhifasongjilu = tongzhifasongjiluService.selectById(id);
        return R.ok().put("data", tongzhifasongjilu);
    }

    @RequestMapping("/save")
    @SysLog("新增通知发送记录")
    public R save(@RequestBody TongzhifasongjiluEntity tongzhifasongjilu, HttpServletRequest request){
        tongzhifasongjiluService.insert(tongzhifasongjilu);
        return R.ok();
    }

    @RequestMapping("/update")
    @Transactional
    @SysLog("修改通知发送记录")
    public R update(@RequestBody TongzhifasongjiluEntity tongzhifasongjilu, HttpServletRequest request){
        tongzhifasongjiluService.updateById(tongzhifasongjilu);
        return R.ok();
    }

    @RequestMapping("/delete")
    @SysLog("删除通知发送记录")
    public R delete(@RequestBody Long[] ids){
        tongzhifasongjiluService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
}
