package com.karrecy.common.enums;

/**
 * 订单状态
 */
public enum OrderStatus {

    /**
     * 待支付
     */
    PENDING_PAYMENT(0, "待支付"),
    /**
     * 待接单 (商家或跑腿, 取决于订单类型)
     */
    PENDING_ACCEPTANCE(1, "待接单"),
    /**
     * 待配送 (等待跑腿接单或取货)
     */
    PENDING_DELIVER(2, "待配送"),
    /**
     * 配送中
     */
    DELIVERING(3, "配送中"),
    /**
     * 已送达
     */
    DELIVERED(4, "已送达"),
    /**
     * 已取消
     */
    CANCELED(5, "已取消"),
    /**
     * 备货中 (仅外卖订单, 商家已接单)
     */
    PREPARING(6, "备货中"),
    /**
     * 已完成
     */
    COMPLETED(10, "已完成"),
    /**
     * 已申诉
     */
    CLOSED(11, "已申诉");

    private final Integer code;
    private final String description;

    OrderStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }


    public Integer getCode() {
        return code;
    }

    public String getString() {
        return description;
    }
    
    public static String getString(Integer code) {
        for (OrderStatus status : OrderStatus.values()) {
            if (status.getCode().equals(code)) {
                return status.getString();
            }
        }
        return "未知";
    }

}
