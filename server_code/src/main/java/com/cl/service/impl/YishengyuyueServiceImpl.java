package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.Date;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;


import com.cl.dao.YishengyuyueDao;
import com.cl.entity.YishengyuyueEntity;
import com.cl.service.YishengyuyueService;
import com.cl.entity.view.YishengyuyueView;
import com.cl.service.JiuzhentongzhiService;
import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.service.NotificationSendService;

@Service("yishengyuyueService")
public class YishengyuyueServiceImpl extends ServiceImpl<YishengyuyueDao, YishengyuyueEntity> implements YishengyuyueService {

    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    @Autowired
    private NotificationSendService notificationSendService;
    	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<YishengyuyueEntity> page = this.selectPage(
                new Query<YishengyuyueEntity>(params).getPage(),
                new EntityWrapper<YishengyuyueEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
		  Page<YishengyuyueView> page =new Query<YishengyuyueView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
	@Override
	public List<YishengyuyueView> selectListView(Wrapper<YishengyuyueEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public YishengyuyueView selectView(Wrapper<YishengyuyueEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}
	

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<YishengyuyueEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }

    @Override
    @Transactional
    public void saveWithNotification(YishengyuyueEntity yishengyuyue) {
        this.insert(yishengyuyue);
        
        JiuzhentongzhiEntity tongzhi = new JiuzhentongzhiEntity();
        tongzhi.setTongzhibianhao(UUID.randomUUID().toString().replace("-", "").substring(0, 10));
        tongzhi.setYishengzhanghao(yishengyuyue.getYishengzhanghao());
        tongzhi.setDianhua(yishengyuyue.getDianhua());
        tongzhi.setJiuzhenshijian(yishengyuyue.getYuyueshijian());
        tongzhi.setZhanghao(yishengyuyue.getZhanghao());
        tongzhi.setShouji(yishengyuyue.getShouji());
        tongzhi.setTongzhibeizhu("您已成功预约医生，请按时就诊！");
        tongzhi.setTongzhishijian(new Date());
        tongzhi.setZhuangtai("待发送");
        tongzhi.setChongshicishu(0);
        tongzhi.setAddtime(new Date());
        jiuzhentongzhiService.insert(tongzhi);
        
        notificationSendService.sendNotification(tongzhi);
    }

}
