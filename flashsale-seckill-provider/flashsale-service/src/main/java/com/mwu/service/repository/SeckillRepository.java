package com.mwu.service.repository;

import com.mwu.service.entity.Seckill;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Repository
public interface SeckillRepository  extends JpaRepository<Seckill, Long> {
    @Modifying
    @Transactional
    @Query("update Seckill s set s.number = s.number - 1 " +
            "where s.id = :seckillId " +
            "and s.startTime <= :killTime " +
            "and s.endTime >= :killTime " +
            "and s.number > 0")
    int reduceNumber(@Param("seckillId") Long seckillId, @Param("killTime") Date killTime);







    Page<Seckill> findByGoodsIdContains(Integer goodsId, Pageable pageable);
}
