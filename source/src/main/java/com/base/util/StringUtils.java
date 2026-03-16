package com.base.util;

import org.apache.commons.lang3.RandomStringUtils;

public class StringUtils {
    public static String generateRandomString(int length) {
        return org.apache.commons.lang3.RandomStringUtils.randomAlphanumeric(length).toLowerCase();
    }
}
