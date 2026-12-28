package be.commit_wealth.dto;

import be.commit_wealth.model.Wallet;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CreateWalletResponseDto {
    private UUID walletId;

    private String walletName;
}
