package com.panut.centralbanking.userservice.cleanup;

import com.panut.centralbanking.userservice.infrastructure.repository.UserCredentialProfileRepository;
import com.panut.centralbanking.userservice.infrastructure.repository.UserProfileRepository;
import com.panut.centralbanking.userservice.infrastructure.repository.UserRepository;
import com.panut.centralbanking.userservice.testrepository.UserRoleTestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RepositoryCleanup {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository profileRepository;

    @Autowired
    private UserCredentialProfileRepository credentialProfileRepository;

    @Autowired
    private UserRoleTestRepository userRoleTestRepository;



    public void hardCleanup(List<String> userIds) {
        if (userIds.isEmpty())
            return;


        userIds.forEach(id -> {
            profileRepository.deleteById(id).block();
            credentialProfileRepository.deleteById(id).block();
            userRoleTestRepository.deleteByUserId(id).block();
        });


        userRepository.deleteAllById(userIds).block();
    }

}
