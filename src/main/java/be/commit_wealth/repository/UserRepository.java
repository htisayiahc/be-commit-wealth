package be.commit_wealth.repository;

import be.commit_wealth.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByUsername(String username);

    Optional<User> findByUsernameAndPassword(String username, String password);

    // Custom query method generated automatically by Spring Data
    Optional<User> findByEmail(String email);
}
