package be.commit_wealth.dto;

import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Data
@Getter
public class DeleteWalletRequestDto {

    private UUID walletId;
}
