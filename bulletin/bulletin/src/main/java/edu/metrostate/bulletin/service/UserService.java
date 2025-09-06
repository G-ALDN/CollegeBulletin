package edu.metrostate.bulletin.service;

import edu.metrostate.bulletin.model.Account;
import edu.metrostate.bulletin.repo.AccountRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    AccountRepo accountRepo;



    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        //System.out.println("[UserService] Attempting to load user: " + username);

        Optional<Account> userOpt = accountRepo.findById(username);
        if (userOpt.isPresent()) {
            Account account = userOpt.get();

//            System.out.println("[UserService] Found account: " + account.getAccountId());
//            System.out.println("[UserService] Raw roles from DB: " + account.getRole());

            String[] roles = getRoles(account);
//            System.out.println("[UserService] Parsed roles: ");
//            for (String role : roles) {
//                System.out.println(" - " + role);
//            }

            UserDetails userDetails = User.builder()
                    .username(account.getAccountId())
                    .password(account.getPassword())
                    .roles(roles) // Spring will automatically add "ROLE_" prefix
                    .build();

//            System.out.println("[UserService] Granted authorities: ");
//            userDetails.getAuthorities().forEach(auth -> System.out.println(" - " + auth.getAuthority()));

            return userDetails;
        } else {
//            System.out.println("[UserService] No account found for username: " + username);
            throw new UsernameNotFoundException("No account found for username: " + username);
        }
    }

    private String[] getRoles(Account account) {
        return account.getRole().split(",");
    }
}
