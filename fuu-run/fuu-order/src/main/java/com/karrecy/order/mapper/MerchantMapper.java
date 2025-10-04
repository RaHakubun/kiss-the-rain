package com.karrecy.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.karrecy.order.domain.po.Merchant;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MerchantMapper extends BaseMapper<Merchant> {
}
