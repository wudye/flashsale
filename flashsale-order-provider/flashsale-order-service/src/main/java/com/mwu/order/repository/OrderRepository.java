package com.mwu.order.repository;

import com.mwu.order.entity.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
@Repository
public interface OrderRepository extends MongoRepository<Order, String> {

    void deleteBySeckillId(BigInteger seckillId);

    long countBySeckillId(BigInteger seckillId);
}
