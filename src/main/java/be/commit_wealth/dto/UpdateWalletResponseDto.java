package be.commit_wealth.dto;


import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class UpdateWalletResponseDto {


    private UUID walletId;

    private String walletName;
}
