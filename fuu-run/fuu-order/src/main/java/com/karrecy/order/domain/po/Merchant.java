package com.karrecy.order.domain.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("merchant")
public class Merchant implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String name;

    private String logo;

    private String addressDetail;

    private String lon;

    private String lat;

    private String contactName;

    private String contactPhone;

    private String businessLicenseUrl;

    private String foodLicenseUrl;

    private Long ownerUid;

    private Long schoolId;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
