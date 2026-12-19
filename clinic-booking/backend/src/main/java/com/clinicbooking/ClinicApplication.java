package com.clinicbooking;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ClinicApplication {

    static {
        // Run the app in UTC. The database stores UTC times anyway, and some
        // PostgreSQL builds reject old time zone names that Windows Java reports,
        // such as "Asia/Calcutta".
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    public static void main(String[] args) {
        SpringApplication.run(ClinicApplication.class, args);
    }
}