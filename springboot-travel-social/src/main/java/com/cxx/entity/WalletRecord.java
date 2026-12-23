package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 钱包收支记录表
 * </p>
 *
 * @author cxx
 * @since 2026-01-06
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("wallet_record")
public class WalletRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联钱包表主键
     */
    @TableField("wallet_id")
    private Long walletId;

    /**
     * 关联用户表主键
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 交易金额（正数：收入，负数：支出）
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 交易类型（income：收入，expense：支出）
     */
    @TableField("type")
    private String type;

    /**
     * 业务类型（recharge：充值，withdraw：提现，consume：消费）
     */
    @TableField("biz_type")
    private String bizType;

    /**
     * 关联业务ID
     */
    @TableField("biz_id")
    private String bizId;

    /**
     * 交易描述
     */
    @TableField("description")
    private String description;

    /**
     * 交易前余额
     */
    @TableField("before_balance")
    private BigDecimal beforeBalance;

    /**
     * 交易后余额
     */
    @TableField("after_balance")
    private BigDecimal afterBalance;

    /**
     * 交易时间
     */
    @TableField("trade_time")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date tradeTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 逻辑删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}