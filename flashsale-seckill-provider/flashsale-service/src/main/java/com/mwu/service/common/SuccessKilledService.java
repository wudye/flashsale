package com.mwu.service.common;



import com.mwu.service.entity.SuccessKilled;
import com.mwu.service.repository.SuccessKillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 
 */
@Service
public class SuccessKilledService {
    @Autowired
    private SuccessKillRepository successKilledMapper;
    public List<SuccessKilled> findBySeckillId(Long seckillId) {

        return successKilledMapper.findBySeckillId(seckillId);
    }
}
