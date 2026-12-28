package be.commit_wealth.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class GetWalletListResponseDto {

    List<WalletResponseDto> wallets;

    @Getter
    @Setter
    public static class WalletResponseDto {
        UUID walletId;

        String walletName;

        String walletType;

        BigDecimal startSummary;
    }

}



