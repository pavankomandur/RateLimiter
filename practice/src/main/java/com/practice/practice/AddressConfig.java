package com.practice.practice;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class AddressConfig {

    @Value("#{${my.address}}")
    private Map<String, String> valuesMap;

    public String getAddressMap() throws Exception {
       log.info(valuesMap.get("pavan_zip"));
        return null;
    }
}