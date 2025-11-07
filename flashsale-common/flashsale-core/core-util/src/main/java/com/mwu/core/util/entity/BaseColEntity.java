package com.mwu.core.util.entity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@MappedSuperclass
//@EntityListeners(AuditingEntityListener.class)
public class BaseColEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 5844391225728004746L;


    /*

    JpaAuditingConfig 的作用
启用审计：@EnableJpaAuditing 打开 Spring Data JPA 的审计功能，使 @CreatedDate、@LastModifiedDate 在插入/更新时自动写入时间。
暴露审计人提供者：注册一个 AuditorAware<?> Bean，供 @CreatedBy、@LastModifiedBy 解析当前用户。
     */
    //@CreatedDate
    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;


  //  @LastModifiedDate
    @CreationTimestamp
    @Column(name = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /*

    SecurityAuditorAware 的作用
告诉 JPA“当前用户是谁”：通常从 Spring Security 的 SecurityContext 读取用户名，读不到时返回一个默认值（如 system），用于填充 @CreatedBy、@LastModifiedBy。
     */
//    @CreatedBy
//    @Column(name = "create_user", updatable = false)
//    private String createUser;
//
//    @LastModifiedBy
//    @Column(name = "update_user")
//    private String updateUser;
}
