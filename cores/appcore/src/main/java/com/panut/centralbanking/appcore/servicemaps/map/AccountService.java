package com.panut.centralbanking.appcore.servicemaps.map;

import com.panut.centralbanking.appcore.servicemaps.FullPath;
import com.panut.centralbanking.appcore.servicemaps.ServiceIds;

public class AccountService {
    private static final String ID = ServiceIds.ACCOUNTSERVICE;


    public static final String BALANCE_CHANGE_PER_TRANSACTION_METHOD = "/balance/per-transaction";
    public static final String BALANCE_CHANGE_PER_TRANSACTION_FULL_PATH = FullPath.loadBalancedOf(
            ID, BALANCE_CHANGE_PER_TRANSACTION_METHOD);


    public static final String ACCOUNTS_STATE_VERIFY_METHOD = "/state/accounts";
    public static final String ACCOUNTS_STATE_VERIFY_FULL_PATH = FullPath.loadBalancedOf(
            ID, ACCOUNTS_STATE_VERIFY_METHOD);


    public static final String ACCOUNTS_INFO_FOR_TRANSACTION_METHOD = "/info/for-transaction";
    public static final String ACCOUNTS_INFO_FOR_TRANSACTION_FULL_PATH = FullPath.loadBalancedOf(
            ID, ACCOUNTS_INFO_FOR_TRANSACTION_METHOD);



    public static final String GET_PROCESSED_BALANCE_CHANGE_EVENT_METHOD = "/event/balance/get-processed";
    public static final String GET_PROCESSED_BALANCE_CHANGE_EVENT_FULL_PATH = FullPath.loadBalancedOf(
            ID, GET_PROCESSED_BALANCE_CHANGE_EVENT_METHOD);




    public static final String GET_ACCOUNT_IDS_FROM_NUMBERS_METHOD = "/info/ids-from-numbers";
    public static final String GET_ACCOUNT_IDS_FROM_NUMBERS_FULL_PATH = FullPath.loadBalancedOf(
            ID, GET_ACCOUNT_IDS_FROM_NUMBERS_METHOD);


    public static final String LOOKUP_OVERDRAFTS_METHOD = "/overdraft/lookup";
    public static final String LOOKUP_OVERDRAFTS_FULL_PATH = FullPath.loadBalancedOf(
            ID, LOOKUP_OVERDRAFTS_METHOD);




}
