package edu.metrostate.bulletin.repo;

import edu.metrostate.bulletin.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import edu.metrostate.bulletin.model.Account;

import java.util.Optional;

@Repository
public interface AccountRepo extends JpaRepository<Account, String> {
    Optional<Account> findByEmail(String email);

}
