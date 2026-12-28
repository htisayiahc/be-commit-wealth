package be.commit_wealth.services;

import be.commit_wealth.constants.ConstantValue;
import be.commit_wealth.dto.*;
import be.commit_wealth.model.CustomUserDetails;
import be.commit_wealth.model.Wallet;
import be.commit_wealth.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;

    public GetWalletResponseDto getWallet(CustomUserDetails userDetails, UUID walletId) {
        log.info("Getting wallet for user {} by using {} (walletId)", userDetails.getUsername(), walletId);

        Wallet wallet = this.checkUserOwnerValidator(userDetails.getUserId(), walletId);

        GetWalletResponseDto responseDto = new GetWalletResponseDto();
        responseDto.setWalletId(wallet.getId());
        responseDto.setWalletName(wallet.getWalletName());
        responseDto.setWalletType(wallet.getWalletType());

        return responseDto;
    }

    public GetWalletListResponseDto getWalletList(CustomUserDetails userDetails) {
        Optional<List<Wallet>> wallets = walletRepository.findByUserId(userDetails.getUserId());
        log.info("getWalletList: wallets length {}", wallets.stream().count());

        GetWalletListResponseDto responseDto = new GetWalletListResponseDto();

        log.info("getWalletList: Loading wallets to response");
        wallets.ifPresent(walletList -> {
            List<GetWalletListResponseDto.WalletResponseDto> walletListResponseDtoList = new ArrayList<>();

            walletList.forEach(wallet -> {
                GetWalletListResponseDto.WalletResponseDto walletResponseDto = new GetWalletListResponseDto.WalletResponseDto();
                walletResponseDto.setWalletId(wallet.getId());
                walletResponseDto.setWalletName(wallet.getWalletName());
                walletResponseDto.setWalletType(wallet.getWalletType());
                walletResponseDto.setStartSummary(wallet.getSummary());
                walletListResponseDtoList.add(walletResponseDto);
            });

            responseDto.setWallets(walletListResponseDtoList);

            log.info("getWalletList: Finished loading wallets to response");
        });

        return responseDto;
    }

    public CreateWalletResponseDto createWallet(CustomUserDetails userDetails, CreateWalletRequestDto dto) {
        Optional<Wallet> wallet = walletRepository.findByUserIdAndWalletName(userDetails.getUserId(), dto.getWalletName());

        if (wallet.isPresent()) {
            log.warn("Existing dto name: {}", dto.getWalletName());
            throw new DuplicateFormatFlagsException(ConstantValue.WALLET_NAME_DUPLICATE_ERROR_MESSAGE);
        }

        log.info("Creating wallet for user {}", userDetails.getUserId());
        Wallet walletEntity = new Wallet(
                userDetails.getUserId(),
                dto.getWalletName(),
                dto.getWalletType()
        );

        Wallet savedWallet = walletRepository.save(walletEntity);
        log.info("Successfully created walletName : {}", savedWallet.getWalletName());

        CreateWalletResponseDto responseDto = new CreateWalletResponseDto();
        responseDto.setWalletId(savedWallet.getId());
        responseDto.setWalletName(savedWallet.getWalletName());


        return responseDto;
    }

    public UpdateWalletResponseDto updateWallet(CustomUserDetails userDetails, UpdateWalletRequestDto dto) {
        Wallet wallet = this.checkUserOwnerValidator(userDetails.getUserId(), dto.getWalletId());

        wallet.setWalletName(dto.getWalletName());
        wallet.setWalletType(dto.getWalletType());
        wallet.setStartBalance(dto.getStartSummary());

        Wallet updatedWallet = walletRepository.save(wallet);
        log.info("Successfully updated walletName : {}", updatedWallet.getWalletName());

        UpdateWalletResponseDto updateWalletResponseDto = new UpdateWalletResponseDto();
        updateWalletResponseDto.setWalletId(updatedWallet.getId());
        updateWalletResponseDto.setWalletName(updatedWallet.getWalletName());

        return updateWalletResponseDto;
    }

    public DeleteWalletResponseDto deleteWallet(CustomUserDetails userDetails, UUID walletId) {
        Wallet wallet = this.checkUserOwnerValidator(userDetails.getUserId(), walletId);
        log.info("Deleting walletName : {}", wallet.getWalletName());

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
            log.warn("Wallet not found for userId: {}, walletId: {}", userId, walletId);
            throw new RuntimeException("Wallet not found");
        }

        log.info("Wallet found for userId: {}, walletId: {}", userId, walletId);

        return wallet.get();
    }


}
