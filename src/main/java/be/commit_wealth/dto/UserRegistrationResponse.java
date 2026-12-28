package be.commit_wealth.dto;

import be.commit_wealth.model.User;
import lombok.*;

import java.util.UUID;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationResponse {
    private UUID userId;

    private String username;
}
