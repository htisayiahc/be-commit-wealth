package be.commit_wealth.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Getter
public class CreateWalletRequestDto {

    String walletName;

    String walletType;

    BigDecimal startSummary;
}
