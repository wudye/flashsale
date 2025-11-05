package com.mwu.common.FlywayTest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FlywayTestService {
    @Autowired
    private TestAccountRepository testAccountRepository;
    @Autowired
    private TestProductRepository testProductRepository;
    public void test() {
        TestAccount testAccount = new TestAccount();
        testAccount.setUsername("flyway_test1");

        testAccountRepository.save(testAccount);
        TestProduct testProduct = new TestProduct();
        testProduct.setName("flyway_test_product1");
        testProductRepository.save(testProduct);
        System.out.println("test successful");

    }
}
