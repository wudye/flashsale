package com.mwu.api.service;


import com.mwu.api.vo.GoodsVO;

import java.io.Serializable;
import java.util.List;

/**
 *
 * 
 * 
 */
public interface GoodsService {

    /**
     * @param goodsId
     * @param fileUrl
     */
    void uploadGoodsPhoto(long goodsId, String fileUrl);

    /**
     * @param goods
     */
    void addGoods(GoodsVO goods);

    List<GoodsVO> findMany();

    GoodsVO findById(Serializable goodsId);
}
