package kz.iitu.springlab;

import kz.iitu.springlab.security.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class SpringLab01Application {

    public static void main(String[] args) {
        SpringApplication.run(SpringLab01Application.class, args);
    }

    @Bean
    CommandLineRunner fixPasswords(AppUserRepository repo, PasswordEncoder encoder) {
        return args -> {
            repo.findAll().forEach(u -> {
                String correctPass = u.getUsername().equals("admin") ? "admin123" : "user123";
                String newHash = encoder.encode(correctPass);
                System.out.println(">>> FORCE UPDATING HASH for " + u.getUsername() + " to " + newHash);
                u.setPasswordHash(newHash);
                repo.save(u);
            });
        };
    }
}
