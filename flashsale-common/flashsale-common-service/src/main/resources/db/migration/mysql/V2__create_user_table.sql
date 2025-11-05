CREATE TABLE test_account (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                              username VARCHAR(100) NOT NULL UNIQUE,
                              create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                              create_user VARCHAR(100) NOT NULL DEFAULT 'system',
                              update_user VARCHAR(100) DEFAULT NULL
);