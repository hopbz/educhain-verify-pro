package com.educhain.verify.service;

import com.educhain.verify.config.AppProperties;
import com.educhain.verify.exception.BlockchainBusinessException;
import com.educhain.verify.exception.BlockchainUnavailableException;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.response.PollingTransactionReceiptProcessor;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BlockchainService {
    private static final BigInteger GAS_LIMIT = BigInteger.valueOf(700_000);
    private final AppProperties appProperties;
    private Web3j web3j;
    private Credentials credentials;

    @PostConstruct
    void initializeClient() {
        if (!appProperties.getBlockchain().isEnabled()) return;
        requireChainConfiguration();
        web3j = Web3j.build(new HttpService(appProperties.getBlockchain().getRpcUrl()));
        credentials = Credentials.create(readPrivateKey());
        appProperties.getBlockchain().setIssuerPrivateKey(null);
    }

    @PreDestroy
    void closeClient() {
        if (web3j != null) web3j.shutdown();
    }

    public BlockchainIssueResult issueCertificate(String certificateUid, String studentWallet, String certificateHash, String metadataUri) {
        if (!appProperties.getBlockchain().isEnabled()) {
            return new BlockchainIssueResult(null, null, certificateHash, true, "Lưu trữ cục bộ");
        }
        requireChainConfiguration();
        if (studentWallet == null || !studentWallet.matches("^0x[0-9a-fA-F]{40}$")) {
            throw new IllegalArgumentException("Địa chỉ ví sinh viên không hợp lệ.");
        }
        Function function = new Function(
                "issueCertificate",
                List.of(new Utf8String(certificateUid), new Address(studentWallet),
                        new Bytes32(hex32ToBytes(certificateHash)), new Utf8String(metadataUri)),
                List.of(new TypeReference<Uint256>() {})
        );
        TransactionReceipt receipt = sendTransaction(function);
        BigInteger tokenId = readUint("tokenIdOf", List.of(new Utf8String(certificateUid)));
        return new BlockchainIssueResult(receipt.getTransactionHash(), tokenId.longValueExact(),
                certificateHash, false, "Đã ghi nhận on-chain");
    }

    public void revokeCertificate(String certificateUid, String reason) {
        if (!appProperties.getBlockchain().isEnabled()) return;
        requireChainConfiguration();
        sendTransaction(new Function(
                "revokeCertificate",
                List.of(new Utf8String(certificateUid), new Utf8String(reason)),
                List.of()
        ));
    }

    public boolean isHashSameOnChain(String certificateUid, String recomputedHash, String storedHash) {
        if (recomputedHash == null || !recomputedHash.equalsIgnoreCase(storedHash)) return false;
        if (!appProperties.getBlockchain().isEnabled()) return true;
        requireChainConfiguration();
        Function function = new Function(
                "verifyCertificate",
                List.of(new Utf8String(certificateUid), new Bytes32(hex32ToBytes(recomputedHash))),
                List.of(new TypeReference<Bool>() {}, new TypeReference<Bool>() {}, new TypeReference<Uint256>() {})
        );
        List<Type> values = call(function);
        return !values.isEmpty() && (Boolean) values.get(0).getValue();
    }

    public byte[] hex32ToBytes(String hex) {
        byte[] data = Numeric.hexStringToByteArray(hex);
        if (data.length != 32) throw new IllegalArgumentException("Hash phải có độ dài 32 byte.");
        return data;
    }

    private synchronized TransactionReceipt sendTransaction(Function function) {
        try {
            BigInteger nonce = web3j.ethGetTransactionCount(credentials.getAddress(), DefaultBlockParameterName.PENDING)
                    .send().getTransactionCount();
            BigInteger gasPrice = web3j.ethGasPrice().send().getGasPrice();
            long chainId = web3j.ethChainId().send().getChainId().longValueExact();
            RawTransaction transaction = RawTransaction.createTransaction(
                    nonce, gasPrice, GAS_LIMIT, appProperties.getBlockchain().getContractAddress(),
                    BigInteger.ZERO, FunctionEncoder.encode(function)
            );
            byte[] signed = TransactionEncoder.signMessage(transaction, chainId, credentials);
            EthSendTransaction sent = web3j.ethSendRawTransaction(Numeric.toHexString(signed)).send();
            if (sent.hasError()) throw new BlockchainBusinessException("Smart contract từ chối giao dịch: " + sent.getError().getMessage());
            TransactionReceipt receipt = new PollingTransactionReceiptProcessor(web3j, 1_000, 60)
                    .waitForTransactionReceipt(sent.getTransactionHash());
            if (!receipt.isStatusOK()) {
                throw new BlockchainBusinessException("Giao dịch blockchain thất bại: " + receipt.getTransactionHash());
            }
            return receipt;
        } catch (BlockchainBusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BlockchainUnavailableException("Không thể gửi giao dịch blockchain.", e);
        }
    }

    private BigInteger readUint(String name, List<Type> inputs) {
        List<Type> values = call(new Function(name, inputs, List.of(new TypeReference<Uint256>() {})));
        if (values.isEmpty()) throw new IllegalStateException("Smart contract không trả về dữ liệu.");
        return (BigInteger) values.get(0).getValue();
    }

    private List<Type> call(Function function) {
        try {
            String from = credentials.getAddress();
            EthCall response = web3j.ethCall(
                    Transaction.createEthCallTransaction(from, appProperties.getBlockchain().getContractAddress(), FunctionEncoder.encode(function)),
                    DefaultBlockParameterName.LATEST
            ).send();
            if (response.hasError()) throw new BlockchainBusinessException("Smart contract từ chối truy vấn: " + response.getError().getMessage());
            return FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        } catch (BlockchainBusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BlockchainUnavailableException("Không thể đọc dữ liệu blockchain.", e);
        }
    }

    private void requireChainConfiguration() {
        AppProperties.Blockchain chain = appProperties.getBlockchain();
        if (isBlank(chain.getRpcUrl()) || isBlank(chain.getContractAddress())
                || (isBlank(chain.getIssuerPrivateKey()) && isBlank(chain.getIssuerPrivateKeyFile()))) {
            throw new IllegalStateException("Thiếu cấu hình RPC, địa chỉ smart contract hoặc private key secret file.");
        }
    }

    private String readPrivateKey() {
        String secretFile = appProperties.getBlockchain().getIssuerPrivateKeyFile();
        if (!isBlank(secretFile)) {
            try {
                return Files.readString(Path.of(secretFile)).trim();
            } catch (Exception e) {
                throw new IllegalStateException("Không thể đọc ISSUER_PRIVATE_KEY_FILE.", e);
            }
        }
        log.warn("ISSUER_PRIVATE_KEY environment variable is deprecated; use ISSUER_PRIVATE_KEY_FILE or a secrets manager.");
        return appProperties.getBlockchain().getIssuerPrivateKey().trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public record BlockchainIssueResult(String txHash, Long tokenId, String onChainHash, boolean localMode, String note) {}
}
