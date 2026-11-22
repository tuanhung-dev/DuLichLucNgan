package vn.edu.lucngan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class DuLichLucNganApplication {
    public static void main(String[] args) {
        SpringApplication.run(DuLichLucNganApplication.class, args);
    }
}
