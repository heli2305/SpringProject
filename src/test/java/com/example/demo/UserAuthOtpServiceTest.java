package com.example.demo;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.OtpStatus;
import com.example.demo.service.UserService;
import com.example.demo.util.PasswordUtil;

@SpringBootTest
class UserAuthOtpServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void testRegisterVerifyOtpAndLoginFlow() {
        String username = "testuser_otp";
        String email = "testuser_otp@example.com";

        boolean created = userService.register(username, "secret123", email, "Người Dùng Test", "0912345678");
        assertThat(created).isTrue();

        User saved = userService.findByEmail(email);
        assertThat(saved).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(0);
        assertThat(saved.getOtp()).hasSize(6);
        assertThat(PasswordUtil.isHashed(saved.getPassWord())).isTrue();

        // Wrong OTP fails
        assertThat(userService.verifyOtp(email, "000000")).isEqualTo(OtpStatus.INVALID_OTP);

        // Expired OTP fails
        saved.setOtpExpiry(LocalDateTime.now().minusMinutes(1));
        userRepository.save(saved);
        assertThat(userService.verifyOtp(email, saved.getOtp())).isEqualTo(OtpStatus.EXPIRED_OTP);

        // Resend generates fresh valid OTP
        assertThat(userService.resendOtp(email)).isEqualTo(OtpStatus.SUCCESS);
        User refreshed = userService.findByEmail(email);
        assertThat(userService.verifyOtp(email, refreshed.getOtp())).isEqualTo(OtpStatus.SUCCESS);

        User activated = userService.findByEmail(email);
        assertThat(activated.getStatus()).isEqualTo(1);
        assertThat(activated.getOtp()).isNull();

        // Login works with correct password and fails with wrong password
        assertThat(userService.login(username, "secret123")).isNotNull();
        assertThat(userService.login(username, "wrongpass")).isNull();
    }
}
