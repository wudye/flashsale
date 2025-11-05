package com.mwu.common.api.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class DictSimpleDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 编码
     */
    private String dictCode;

    /**
     * key
     */
    private String dictKey;

    /**
     * 值
     */
    private String dictValue;

    /**
     * 菜单排序
     */
    private Long sortNo;

}
