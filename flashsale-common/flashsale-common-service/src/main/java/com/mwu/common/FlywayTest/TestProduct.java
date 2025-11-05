package com.mwu.common.FlywayTest;

import com.mwu.core.util.entity.BaseColEntity;
import jakarta.persistence.*;
import lombok.Setter;

@Setter
@Entity
@Table(name="test_product")
public class TestProduct extends BaseColEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String updateUser="flyway";
    private String createUser="flyway";
}
