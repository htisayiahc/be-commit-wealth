package be.commit_wealth.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class GetWalletListResponseDto {

    List<WalletListResponseDto> wallets;

    @Getter
    @Setter
    public static class WalletListResponseDto {
        String walletName;

        String walletType;

        BigDecimal startSummary;
    }

}



