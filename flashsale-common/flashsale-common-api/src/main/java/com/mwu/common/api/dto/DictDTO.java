package com.mwu.common.api.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
@Data

//表示在生成这些方法时不会调用父类的 equals 和 hashCode 方法。这通常适用于没有继承关系或不需要考虑父类字段的场景。
@EqualsAndHashCode(callSuper = false)
public class DictDTO {


    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private String id;

    /**
     * 上级id
     */
    private String parentId;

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
     * 所属系统
     */
    private String systemCode;

    /**
     * 描述
     */
    private String description;

    /**
     * 菜单排序
     */
    private Long sortNo;
}
