package com.karrecy.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.karrecy.order.domain.po.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
