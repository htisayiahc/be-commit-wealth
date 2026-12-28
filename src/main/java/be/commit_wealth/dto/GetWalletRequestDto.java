package be.commit_wealth.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor
public class GetWalletRequestDto {
    private UUID walletId;
}
