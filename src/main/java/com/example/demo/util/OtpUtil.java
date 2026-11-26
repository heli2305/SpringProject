package com.example.demo.util;

import java.security.SecureRandom;

public final class OtpUtil {

    public static final int OTP_LENGTH = 6;
    public static final int OTP_EXPIRY_MINUTES = 5;

    private static final SecureRandom RANDOM = new SecureRandom();

    private OtpUtil() {
    }

    public static String generateOtp() {
        int bound = (int) Math.pow(10, OTP_LENGTH);
        int value = RANDOM.nextInt(bound);
        return String.format("%0" + OTP_LENGTH + "d", value);
    }
}
