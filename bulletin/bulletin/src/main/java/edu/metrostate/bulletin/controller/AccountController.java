package edu.metrostate.bulletin.controller;

import edu.metrostate.bulletin.model.Account;
import edu.metrostate.bulletin.model.RoleUpdateRequest;
import edu.metrostate.bulletin.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public AccountController(AccountService accountService, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.accountService = accountService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    // Create a new account (Signup)
    @PostMapping("/signup")
    public ResponseEntity<Account> signup(@RequestBody Account account) {
        // You should add validation here or in the service layer
        System.out.println(account);
        Account newAccount = accountService.addAccount(account);
        return new ResponseEntity<>(newAccount, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Account loginRequest, HttpServletRequest request) {
        try {
            UsernamePasswordAuthenticationToken authRequest =
                    new UsernamePasswordAuthenticationToken(loginRequest.getAccountId(), loginRequest.getPassword());

            Authentication authentication = authenticationManager.authenticate(authRequest);

            SecurityContextHolder.getContext().setAuthentication(authentication);
            request.getSession(true).setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    SecurityContextHolder.getContext()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Login successful");

            Account account = accountService.getAccount(loginRequest.getAccountId());
            response.put("account", account);

            response.put("redirectUrl", "/home");

            return ResponseEntity.ok(response);

        } catch (AuthenticationException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    // Get all accounts
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        List<Account> accounts = accountService.getAllAccounts();
        return new ResponseEntity<>(accounts, HttpStatus.OK);
    }

    // Get account by ID
    @GetMapping("/{accountid}")
    public ResponseEntity<Account> getAccountById(@PathVariable String accountid) {
        Account account = accountService.getAccount(accountid);
        if (account != null) {
            return new ResponseEntity<>(account, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

   // Update account (profile)
   @PutMapping("/{accountid}")
   public ResponseEntity<?> updateAccount(
           @PathVariable String accountid,
           @RequestBody Map<String, String> payload) {
       String email = payload.get("email");
       String oldPassword = payload.get("oldPassword");
       String newPassword = payload.get("password");

       Account account = accountService.getAccount(accountid);
       if (account == null) {
           return new ResponseEntity<>("Account not found", HttpStatus.NOT_FOUND);
       }

       // Validate old password if changing password
       if (newPassword != null && !newPassword.isEmpty()) {
           if (oldPassword == null || oldPassword.isEmpty()) {
               return new ResponseEntity<>("Old password is required to change password", HttpStatus.BAD_REQUEST);
           }
           if (!passwordEncoder.matches(oldPassword, account.getPassword())) {
               Map<String, String> response = new HashMap<>();
               response.put("message", "Invalid old password");
               return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
           }
           account.setPassword(passwordEncoder.encode(newPassword));
       }

       // Update email
       if (email != null && !email.isEmpty()) {
           if (accountService.isEmailTaken(email, accountid)) {
               Map<String, String> response = new HashMap<>();
               response.put("message", "Email already in use");
               return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
           }
           account.setEmail(email);
       }

       accountService.updateAccount(account);
       return new ResponseEntity<>(account, HttpStatus.OK);
   }

    // Delete account
    @DeleteMapping("/{accountid}")
    public ResponseEntity<Void> deleteAccount(@PathVariable String accountid) {
        Account account = accountService.getAccount(accountid);
        if (account != null) {
            accountService.deleteAccount(accountid);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/{accountId}/role")
    public ResponseEntity<Account> changeRole(@PathVariable String accountId, @RequestBody RoleUpdateRequest request) {
        Account account = accountService.getAccount(accountId);
        if (account != null) {
            account.setRole(request.getRole());
            Account updatedAccount = accountService.updateAccount(account);
            return new ResponseEntity<>(updatedAccount, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // Get all admins
    @GetMapping("/admins")
    public ResponseEntity<List<Account>> getAllAdmins() {
        List<Account> admins = accountService.getAllAdmins();
        return new ResponseEntity<>(admins, HttpStatus.OK);
    }

    // Get all content creators
    @GetMapping("/content-creators")
    public ResponseEntity<List<Account>> getAllContentCreators() {
        List<Account> contentCreators = accountService.getAllContentCreators();
        return new ResponseEntity<>(contentCreators, HttpStatus.OK);
    }

    // Get all regular users
    @GetMapping("/users")
    public ResponseEntity<List<Account>> getAllUsers() {
        List<Account> users = accountService.getAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }
}
