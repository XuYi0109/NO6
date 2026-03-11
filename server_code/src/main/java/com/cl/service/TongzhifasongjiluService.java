package com.cl.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.cl.utils.PageUtils;
import com.cl.entity.TongzhifasongjiluEntity;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

public interface TongzhifasongjiluService extends IService<TongzhifasongjiluEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<TongzhifasongjiluEntity> selectListView(Wrapper<TongzhifasongjiluEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<TongzhifasongjiluEntity> wrapper);
   	
   
}
