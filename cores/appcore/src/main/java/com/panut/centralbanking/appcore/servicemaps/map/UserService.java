package com.panut.centralbanking.appcore.servicemaps.map;

import com.panut.centralbanking.appcore.servicemaps.FullPath;
import com.panut.centralbanking.appcore.servicemaps.ServiceIds;

public class UserService {
    private static final String ID = ServiceIds.USERSERVICE;


    public static final String AUTHORIZE_METHOD = "/authorize";
    public static final String AUTHORIZE_FULL_PATH = FullPath.loadBalancedOf(
            ID, AUTHORIZE_METHOD);




}
