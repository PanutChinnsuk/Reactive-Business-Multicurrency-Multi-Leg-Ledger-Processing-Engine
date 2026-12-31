package com.panut.centralbanking.cardservice.application.cards.utils;


import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class CardIndexGenerator {


    public String simpleIndex(final String... sectors) {
        var hashcodes = new StringBuilder("0");

        Arrays.stream(sectors).forEach(sector -> {
            hashcodes.append(sector.hashCode());
        });

        return hashcodes.toString();
    }


    public String simpleIndex(final String any,
                                     final int sectors) {
        var subbed = any.split("_", sectors);
        Arrays.stream(subbed)
                .forEach(a -> System.out.println(a));

        return simpleIndex(subbed);
    }
}
