package com.karrecy.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.karrecy.order.domain.po.ProductCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {
}
