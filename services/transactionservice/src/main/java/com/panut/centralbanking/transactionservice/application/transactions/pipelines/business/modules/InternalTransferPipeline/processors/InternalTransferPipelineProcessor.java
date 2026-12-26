package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.processors;

import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.account.response.queryresult.AccountInfoForTransactionQueryResult;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.application.calculations.conversions.FxRateCurrencyConversion;
import com.panut.centralbanking.transactionservice.application.calculations.profits.FxRateProfitCalculator;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.ledger.CustomTransferLedgerPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.ledger.enums.TransferLedgerPolicyEnum;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.truthsource.CustomPerAccountFxTransferDataPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.results.PerAccountResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1.data.CustomAccountTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.chain.TransferMultiGetPipelineChain;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.FxRateData;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;
import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
public class InternalTransferPipelineProcessor {
    public static PerAccountResult handlePerAccount(final CustomAccountTransferData data,
                                              final AccountInfoForTransactionQueryResult account,
                                              final TransferMultiGetPipelineChain chain) {
        BigDecimal baseAmount = data.getBaseAmount();
        CurrencyCode accountCurrency = account.getAccountCurrency();

        String ledgerAccountId = chain.getLedgerCodeMap()
                .get(data.getLedgerCode().getValue());
        TransactionLineDirection direction = data.getDirection();



        if (account.isBaseCurrency()) {
            var latestConversion = chain.getTargetFxRate(data);

            if (data.hasFxContext() && data.hasProfitContext()) {
                log.info("handlePerAccount: account " + account.getId() +
                        " is base currency, but forced profit with fx rate conversion");

                var fxContext = data.getFxContext();
                var profitContext = data.getProfitContext();

                BigDecimal profit = FxRateProfitCalculator
                        .V1.foreignBuyBaseProfit(profitContext.getForeignAmount(),
                                latestConversion,
                                FxRateData.empty(fxContext.getDirectionForFx()));

                log.info("handlePerAccount: account {} profit, {}",account.getId()
                        , profit);

                return new PerAccountResult(AccountData.V1.accountData(account,
                        baseAmount,
                        profit,
                        ledgerAccountId,
                        direction))
                        .accumelateProfit(profit);

            }

            if (data.hasFxContext()) {
                log.info("handlePerAccount: account " + account.getId() +
                        " is base currency, but forced fx rate conversion");

                BigDecimal converted = getConvertedWithFxConversion(data, account,
                        latestConversion);

                return new PerAccountResult(AccountData.V1.accountData(account,
                        baseAmount,
                        converted,
                        ledgerAccountId,
                        direction)).accumelateConverted(converted);

            }

            log.info("handlePerAccount: account {} is base currency, performed 0 fx rate conversion",
                    account.getId());
            log.info("handlePerAccount: account {} is base currency, forced with converted amount? {}",
                    account.getId() ,data.isCustomizedCovertedAmount());

            BigDecimal converted = baseAmount;
            if (data.isCustomizedCovertedAmount()) {
                converted = data.getCustomConvertedAmount();
            }


            var result = new PerAccountResult(AccountData.V1.accountData(account,
                    baseAmount,
                    converted,
                    ledgerAccountId,
                    direction));

            if (baseAmount.compareTo(converted) != 0)
                return result.accumelateConverted(converted);

            return result;
        }



        if (data.isCustomizedCovertedAmount()) {
            log.info("handlePerAccount: account " + account.getId() + " is not base currency, " +
                    "but has converted amount provided from request, performed 0 fx rate conversion");

            return new PerAccountResult(AccountData.V1.accountData(account,
                    baseAmount,
                    data.getCustomConvertedAmount(),
                    ledgerAccountId,
                    direction));
        }


        var latestConversion = chain.getMyFxRate(accountCurrency);

        if (data.convertFromAnotherForeign()) {
            var anotherForeign = chain.getGetAccountsInfoForTransactionResponse()
                    .getAccount(data.getFxContext().getTargetFxAccountCurrencyId());
            var anotherForeignCurrency = anotherForeign.getAccountCurrency();

            log.info("Account is not base currency, but required to use another foreign as " +
                    "base instead of system base currency, " + anotherForeignCurrency +
                    " to " + accountCurrency);

            latestConversion = chain.getMyFxRate(anotherForeign.getAccountCurrency(),
                    accountCurrency);
        }

        if (latestConversion == null) {
            log.info("Latest conversion is null for fx conversion, keys are: {}",
                    chain.getFxRateMultiGetResponse()
                            .getFxRateMap().keySet());
            throw new SystemMisused(
                    "Custom internal transfer data required latest fx rate conversion but is null." +
                            " current account currency: " + accountCurrency);
        }


        log.info("handlePerAccount: account " + account.getId() + " is not base currency, " +
                "performing fx rate conversion");

        BigDecimal convertedAmount = getConvertedWithFxConversion(data, account,
                latestConversion);

        return new PerAccountResult(AccountData.V1.accountData(account,
                baseAmount,
                convertedAmount,
                ledgerAccountId,
                direction));
    }


    public static String getAccountDataIdentifierKey(final String accountId,
                                               final TransactionLineDirection direction,
                                               final @Nullable String optionalUniqueIdentityKey) {
        if (optionalUniqueIdentityKey != null) {
            log.info("optionalUniqueIdentityKey is not null, return as is");
            return optionalUniqueIdentityKey;
        }


        return accountId + "_" + direction.name();
    }

    public static String getAccountDataIdentifierKey(final AccountData accountData,
                                               final @Nullable String optionalUniqueIdentityKey) {
        return getAccountDataIdentifierKey(accountData.getAccountId(),
                accountData.getDirection(),
                optionalUniqueIdentityKey);
    }

    public static AccountData getModifyingClearingAccountData(final CustomTransferLedgerPolicy policy,
                                                        final Map<String, AccountData> accountData,
                                                        final TransferLedgerPolicyEnum policyEnum) {
        String preferedAccountId = policy.getStoredAccountIdentifier();
        log.info("preferedAccountId, {}", preferedAccountId);

        AccountData clearing = null;

        if (preferedAccountId == null)
            throw new SystemMisused("Custom transfer has policy of " + policyEnum +
                    " that requires an preferedAccountId that leads to account whose purpose " +
                    "is to clear ledger within transaction, but said id is null.");

        TransactionLineDirection direction = null;

        if (policyEnum.FILL_CLEARING_CREDIT())
            direction = TransactionLineDirection.CLEARING_CREDIT;
        if (policyEnum.FILL_CLEARING_DEBIT())
            direction = TransactionLineDirection.CLEARING_DEBIT;

        if (direction == null)
            throw new SystemMisused("Invalid policyEnum to choose direction " +
                    "for getModifyingClearingAccountData");

        String key = getAccountDataIdentifierKey(preferedAccountId,
                direction, null);
        clearing = accountData.get(key);

        if (clearing == null)
            throw new IllegalStateException("Account data to modifying key of " + key +
                    " not found. keys: " + accountData
                    .keySet().toString());

        return clearing;
    }




    private static FxRateData toFxRateData(final CurrencyCode quoteCurrency,
                                    final FxDirection fxDirection) {
        return FxRateData.quote(quoteCurrency, fxDirection);
    }

    private static BigDecimal decideFxConversion(final CustomPerAccountFxTransferDataPolicy policy,
                                          final BigDecimal baseAmount,
                                          final FxRateData fxRateData,
                                          final FxRateGetResponse latestConversion) {
        if (policy.FOREIGN_PRINCIPAL())
            return baseAmount;

        if (policy.FOREIGN_BUY_BASE())
            return FxRateCurrencyConversion
                    .V1.convertDivide(baseAmount, latestConversion,
                            fxRateData);

        if (policy.BASE_BUY_FOREIGN() || policy.FOREIGN_FROM_FOREIGN())
            return FxRateCurrencyConversion
                    .V1.convertMultiply(baseAmount, latestConversion,
                            fxRateData);





        throw new SystemMisused("Invalid CustomPerAccountFxTransferDataPolicy.");
    }

    private static BigDecimal getConvertedWithFxConversion(final CustomAccountTransferData data,
                                                    final AccountInfoForTransactionQueryResult account,
                                                    final FxRateGetResponse latestConversion) {

        var fxContext = data.getFxContext();
        FxDirection directionForFx = data.expectedNotNoneFxDirection()
                .getFxContext().getDirectionForFx();

        FxRateData fxRateData = toFxRateData(account.getAccountCurrency(),
                directionForFx);

        BigDecimal convertedAmount = decideFxConversion(fxContext.getPolicy(),
                data.getBaseAmount(), fxRateData, latestConversion);

        log.info("handlePerAccount: account {} fx direction, {}",account.getId()
                , fxContext.getDirectionForFx());
        log.info("handlePerAccount: account {} converted amount, {}, from base amount, {}, by policy, {}",
                account.getId(), convertedAmount,
                data.getBaseAmount(),
                fxContext.getPolicy()
        );

        return convertedAmount;
    }

}
