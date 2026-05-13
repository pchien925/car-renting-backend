package com.base.util;

import org.apache.commons.lang3.RandomStringUtils;
import java.util.Random;

public class StringUtils {

    public static String generateRandomString(int length) {
        return RandomStringUtils.random(length, 0, 0, true, true, null, new Random()).toLowerCase();
    }

    public static String generateUpperAlphanumeric(int length) {
        char[] chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();
        return RandomStringUtils.random(length, 0, chars.length, false, false, chars, new Random());
    }
}