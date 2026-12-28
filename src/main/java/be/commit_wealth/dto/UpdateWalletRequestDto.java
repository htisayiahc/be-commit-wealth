package be.commit_wealth.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@Getter
public class UpdateWalletRequestDto extends CreateWalletRequestDto {

    UUID walletId;

}
