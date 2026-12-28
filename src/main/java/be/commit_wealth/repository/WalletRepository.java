package be.commit_wealth.repository;

import be.commit_wealth.model.Wallet;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletRepository extends MongoRepository<Wallet, String> {

    Optional<List<Wallet>> findByUserId(UUID userId);

    Optional<Wallet> findByUserIdAndId(UUID userId, UUID walletId);

    Optional<Wallet> findByUserIdAndWalletName(UUID userId, String walletId);
}
