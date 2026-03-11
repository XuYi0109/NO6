package com.cl.dao;

import com.cl.entity.TongzhifasongjiluEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;

import org.apache.ibatis.annotations.Param;

public interface TongzhifasongjiluDao extends BaseMapper<TongzhifasongjiluEntity> {
	
	List<TongzhifasongjiluEntity> selectListView(@Param("ew") Wrapper<TongzhifasongjiluEntity> wrapper);

	List<TongzhifasongjiluEntity> selectListView(Pagination page,@Param("ew") Wrapper<TongzhifasongjiluEntity> wrapper);
	
}
