package com.karrecy.common.enums;

/**
 * 商家状态
 */
public enum MerchantStatus {

    /**
     * 待审核
     */
    PENDING(0, "待审核"),
    /**
     * 审核通过
     */
    APPROVED(1, "已通过"),
    /**
     * 审核拒绝
     */
    REJECTED(2, "已拒绝"),
    /**
     * 已禁用
     */
    DISABLED(3, "已禁用");

    private final Integer code;
    private final String description;

    MerchantStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static MerchantStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (MerchantStatus value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("未知的商家状态:" + code);
    }
}
