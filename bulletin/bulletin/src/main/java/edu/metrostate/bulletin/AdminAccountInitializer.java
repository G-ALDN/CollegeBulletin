package edu.metrostate.bulletin;

import edu.metrostate.bulletin.model.Account;
import edu.metrostate.bulletin.repo.AccountRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    @Autowired
    private AccountRepo accountRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        String adminUsername = "admin";
        String defaultAdminPassword = "admin123";

        if (accountRepo.findById(adminUsername).isEmpty()) {
            Account admin = new Account();
            admin.setAccountId(adminUsername);
            admin.setPassword(passwordEncoder.encode(defaultAdminPassword));
            admin.setRole("ADMIN");
            accountRepo.save(admin);
            System.out.println("Default admin account created: " + adminUsername);
        } else {
            System.out.println("Admin account already exists.");
        }
    }
}

