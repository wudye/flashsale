package com.mwu.common.FlywayTest;

import com.mwu.core.util.entity.BaseColEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "test_account")
public class TestAccount extends BaseColEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username")
    private String username;

    private String updateUser="flyway";
    private String createUser="flyway";
}
