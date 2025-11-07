// java
// File: `src/main/java/com/goodskill/service/pojo/vo/PageVO.java`

package com.mwu.service.pojo.vo;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
public class PageVO<T> implements Serializable {
    private Integer total;
    private List<T> items;

    public PageVO(Page<T> page) {
        long totalElements = page.getTotalElements();
        this.total = totalElements > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) totalElements;
        this.items = page.getContent();
    }
}
