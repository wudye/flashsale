package com.mwu.service.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 秒杀成功明细表
 * </p>
 *
 * 
 * 
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Entity
@Table(name = "success_killed")
@NoArgsConstructor
@AllArgsConstructor
public class SuccessKilled implements Serializable {

    @Serial
    private static final long serialVersionUID=1L;

    /**
     * 秒杀商品
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seckillId;

    /**
     * 用户手机号
     */
    private String userPhone;

    /**
     * 状态标示：-1：无效   0：成功   1：已付款
     */
    private Integer status;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    private String serverIp;

    private String userIp;

    private String userId;


}
