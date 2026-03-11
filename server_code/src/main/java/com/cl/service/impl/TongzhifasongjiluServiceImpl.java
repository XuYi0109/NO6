package com.cl.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.cl.utils.PageUtils;
import com.cl.utils.Query;

import com.cl.dao.TongzhifasongjiluDao;
import com.cl.entity.TongzhifasongjiluEntity;
import com.cl.service.TongzhifasongjiluService;

@Service("tongzhifasongjiluService")
public class TongzhifasongjiluServiceImpl extends ServiceImpl<TongzhifasongjiluDao, TongzhifasongjiluEntity> implements TongzhifasongjiluService {
    	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<TongzhifasongjiluEntity> page = this.selectPage(
                new Query<TongzhifasongjiluEntity>(params).getPage(),
                new EntityWrapper<TongzhifasongjiluEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<TongzhifasongjiluEntity> wrapper) {
		  Page<TongzhifasongjiluEntity> page =new Query<TongzhifasongjiluEntity>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
	@Override
	public List<TongzhifasongjiluEntity> selectListView(Wrapper<TongzhifasongjiluEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

}
