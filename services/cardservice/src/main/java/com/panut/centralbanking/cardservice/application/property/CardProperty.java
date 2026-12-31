package com.panut.centralbanking.cardservice.application.property;

import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Component
@ConfigurationProperties("card")
@Data
public class CardProperty {
    private int expireYears;
    private Long currentEncryptionVersion;
    private Map<Long, String> encryptionVersion;


    public String getEncryptionKey(final Long version) {
        var key = encryptionVersion.get(version);

        if (key == null)
            throw new SystemMisused("Card encryption version does not contain of " +
                    version);

        return key;
    }

    public String getEncryptionKey() {
        return getEncryptionKey(currentEncryptionVersion);
    }

    public LocalDateTime getExpiry() {
        return LocalDateTime.now()
                .plusYears(expireYears);
    }

    public Long getNextEncryptionVersion() {
        return currentEncryptionVersion + 1;
    }
}
