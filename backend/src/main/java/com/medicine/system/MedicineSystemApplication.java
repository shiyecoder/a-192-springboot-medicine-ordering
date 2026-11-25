package com.medicine.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 药品订购系统启动类
 */
@SpringBootApplication
@MapperScan("com.medicine.system.mapper")
public class MedicineSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(MedicineSystemApplication.class, args);
    }
}
