package be.commit_wealth.services;

import be.commit_wealth.constants.ConstantValue;
import be.commit_wealth.dto.*;
import be.commit_wealth.model.CustomUserDetails;
import be.commit_wealth.model.Wallet;
import be.commit_wealth.repository.WalletRepository;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletService {

    WalletRepository walletRepository;

    // We'll finish this later
    public GetWalletResponseDto getWallet(CustomUserDetails userDetails, UUID walletId) {

        Wallet wallet = this.checkUserOwnerValidator(userDetails.getUserId(), walletId);

        GetWalletResponseDto responseDto = new GetWalletResponseDto();
        responseDto.setWalletId(wallet.getId());
        responseDto.setWalletName(wallet.getWalletName());
        return responseDto;
    }

    public GetWalletListResponseDto getWalletList(CustomUserDetails userDetails) {
        Optional<List<Wallet>> wallets = walletRepository.findByUserId(userDetails.getUserId());
        log.info("getWalletList: wallets length {}", wallets.stream().count());

        GetWalletListResponseDto responseDto = new GetWalletListResponseDto();

        log.info("getWalletList: Loading wallets to response");
        wallets.ifPresent(walletList -> {
            List<GetWalletListResponseDto.WalletListResponseDto> walletListResponseDtoList = new ArrayList<>();

            walletList.forEach(wallet -> {
                GetWalletListResponseDto.WalletListResponseDto walletListResponseDto = new GetWalletListResponseDto.WalletListResponseDto();
                walletListResponseDto.setWalletName(wallet.getWalletName());
                walletListResponseDto.setWalletType(wallet.getWalletType());
                walletListResponseDto.setStartSummary(wallet.getSummary());
                walletListResponseDtoList.add(walletListResponseDto);
            });

            responseDto.setWallets(walletListResponseDtoList);

            log.info("getWalletList: Finished loading wallets to response");
        });

        return responseDto;
    }

    public CreateWalletRequestDto createWallet(CustomUserDetails userDetails, CreateWalletRequestDto dto) {
        Optional<Wallet> wallet = walletRepository.findByUserIdAndWalletName(userDetails.getUserId(), dto.getWalletName());

        if (wallet.isPresent()) {
            log.warn("Existing dto name: {}", dto.getWalletName());
            throw new DuplicateFormatFlagsException(ConstantValue.WALLET_NAME_DUPLICATE_ERROR_MESSAGE);
        }

        UUID walletId = UUID.randomUUID();
        Wallet walletEntity = new Wallet(
                walletId,
                dto.getWalletName(),
                dto.getWalletType()
        );

        Wallet savedWallet = walletRepository.save(walletEntity);
        CreateWalletRequestDto responseDto = new CreateWalletRequestDto();
        responseDto.setWalletName(savedWallet.getWalletName());
        responseDto.setWalletType(savedWallet.getWalletType());
        responseDto.setStartSummary(savedWallet.getSummary());

        return responseDto;
    }

    public UpdateWalletResponseDto updateWallet(CustomUserDetails userDetails, UpdateWalletRequestDto dto) {
        Wallet wallet = this.checkUserOwnerValidator(userDetails.getUserId(), dto.getWalletId());

        wallet.setWalletName(dto.getWalletName());
        wallet.setWalletType(dto.getWalletType());
        wallet.setStartBalance(dto.getStartSummary());

        Wallet updatedWallet = walletRepository.save(wallet);

        UpdateWalletResponseDto updateWalletResponseDto = new UpdateWalletResponseDto();
        updateWalletResponseDto.setWalletId(updatedWallet.getId());
        updateWalletResponseDto.setWalletName(updatedWallet.getWalletName());

        return updateWalletResponseDto;
    }

    public DeleteWalletResponseDto deleteWallet(CustomUserDetails userDetails, UUID walletId) {
        Wallet wallet = this.checkUserOwnerValidator(userDetails.getUserId(), walletId);
        LocalDateTime deletedAt = LocalDateTime.now();
        wallet.setDeletedAt(deletedAt);
        wallet.setDeletedBy(userDetails.getUsername());
        wallet.setDeleted(true);
        Wallet deletedWallet = walletRepository.save(wallet);
        DeleteWalletResponseDto responseDto = new DeleteWalletResponseDto();
        responseDto.setWalletName(deletedWallet.getWalletName());

        log.info("{} Wallet is deleted", deletedWallet.getWalletName());
        return responseDto;
    }

    private Wallet checkUserOwnerValidator(UUID userId, UUID walletId) {
        Optional<Wallet> wallet = walletRepository.findByUserIdAndId(userId, walletId);

        if(wallet.isEmpty()) {
            log.info("Wallet not found for userId: {}, walletId: {}", userId, walletId);
            throw new RuntimeException("Wallet not found");
        }

        return wallet.get();
    }


}
