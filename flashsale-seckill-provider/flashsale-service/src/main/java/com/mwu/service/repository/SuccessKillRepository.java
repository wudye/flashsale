package com.mwu.service.repository;

import com.mwu.service.entity.SuccessKilled;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuccessKillRepository extends JpaRepository<SuccessKilled, Long> {
    List<SuccessKilled> findBySeckillId(Long seckillId);

    void deleteBySeckillId(long seckillId);

    long countBySeckillId(Long seckillId);
}
