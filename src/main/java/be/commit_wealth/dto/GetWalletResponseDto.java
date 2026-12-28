package be.commit_wealth.dto;

import be.commit_wealth.model.Wallet;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.util.UUID;

@Getter
@Setter
public class GetWalletResponseDto {
    private UUID walletId;

    private String walletName;

    private String walletType;

}
