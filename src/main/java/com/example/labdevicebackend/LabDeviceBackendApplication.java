package com.example.labdevicebackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.labdevicebackend.mapper")
public class LabDeviceBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(LabDeviceBackendApplication.class, args);
    }

}
