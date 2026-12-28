package be.commit_wealth.controller;

import be.commit_wealth.dto.*;
import be.commit_wealth.model.CustomUserDetails;
import be.commit_wealth.services.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
public class WalletController {


    private final WalletService walletService;

    @PostMapping("/me")
    public ResponseEntity<GetWalletResponseDto> getWallets(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody GetWalletResponseDto request) {
        log.info("Getting wallet for user {}", userDetails.getUsername());
        GetWalletResponseDto responseDto = walletService.getWallet(userDetails, request.getWalletId());
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @PostMapping("/list")
    public ResponseEntity<GetWalletListResponseDto> getListWallets(@AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("Getting wallets for user {}", userDetails.getUsername());
        GetWalletListResponseDto responseDto = walletService.getWalletList(userDetails);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @PostMapping("/create")
    public ResponseEntity<CreateWalletResponseDto> createWallet(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody CreateWalletRequestDto request) {
        log.info("Creating wallet for user {}", userDetails.getUsername());
        CreateWalletResponseDto responseDto = walletService.createWallet(userDetails, request);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @PatchMapping("/update")
    public ResponseEntity<UpdateWalletResponseDto> updateWallet(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody UpdateWalletRequestDto request) {
        log.info("Updating wallet for user {}", userDetails.getUsername());
        UpdateWalletResponseDto responseDto = walletService.updateWallet(userDetails, request);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @PostMapping("/delete")
    public ResponseEntity<DeleteWalletResponseDto> deleteWallet(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody DeleteWalletRequestDto request) {
        log.info("Deleting wallet for user {}", userDetails.getUsername());
        DeleteWalletResponseDto responseDto = walletService.deleteWallet(userDetails, request.getWalletId());
        return new ResponseEntity<DeleteWalletResponseDto>(responseDto, HttpStatus.CREATED);
    }
}
