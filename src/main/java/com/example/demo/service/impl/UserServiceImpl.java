package com.example.demo.service.impl;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.EmailService;
import com.example.demo.service.OtpStatus;
import com.example.demo.service.UserService;
import com.example.demo.util.Constant;
import com.example.demo.util.OtpUtil;
import com.example.demo.util.PasswordUtil;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final EmailService emailService;

    public UserServiceImpl(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @Override
    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        User user = get(username.trim());
        if (user == null || user.getPassWord() == null) {
            return null;
        }
        if (PasswordUtil.isHashed(user.getPassWord())) {
            return PasswordUtil.verifyPassword(password, user.getPassWord()) ? user : null;
        }
        if (password.equals(user.getPassWord())) {
            user.setPassWord(PasswordUtil.hashPassword(password));
            userRepository.save(user);
            return user;
        }
        return null;
    }

    @Override
    public User get(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        return userRepository.findByUserName(username.trim()).orElse(null);
    }

    @Override
    public User findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return userRepository.findByEmail(email.trim()).orElse(null);
    }

    @Override
    public boolean register(String username, String password, String email, String fullname, String phone) {
        if (username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isEmpty()
                || checkExistUsername(username.trim())
                || checkExistEmail(email.trim())) {
            return false;
        }

        Date today = new Date(System.currentTimeMillis());
        String hashedPassword = PasswordUtil.hashPassword(password);
        User user = new User(
                email.trim(),
                username.trim(),
                fullname != null ? fullname.trim() : null,
                hashedPassword,
                null,
                Constant.ROLE_USER,
                (phone != null && !phone.isBlank()) ? phone.trim() : null,
                today);

        String otp = OtpUtil.generateOtp();
        user.setStatus(0);
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(OtpUtil.OTP_EXPIRY_MINUTES));

        User saved;
        try {
            saved = userRepository.save(user);
        } catch (RuntimeException e) {
            log.error("Không thể lưu tài khoản mới {}", username, e);
            return false;
        }

        try {
            emailService.sendOtpEmail(saved.getEmail(), saved.getFullName(), otp);
            return true;
        } catch (RuntimeException e) {
            log.error("Gửi email OTP thất bại cho {}, hoàn tác tài khoản vừa tạo", saved.getEmail(), e);
            if (saved.getId() != null) {
                try {
                    userRepository.deleteById(saved.getId());
                } catch (RuntimeException ignored) {
                }
            }
            return false;
        }
    }

    @Override
    public OtpStatus verifyOtp(String email, String otp) {
        if (email == null || email.isBlank()) {
            return OtpStatus.USER_NOT_FOUND;
        }
        User user = findByEmail(email);
        if (user == null) {
            return OtpStatus.USER_NOT_FOUND;
        }
        if (user.getStatus() == 1) {
            return OtpStatus.ALREADY_ACTIVE;
        }
        if (otp == null || otp.isBlank() || user.getOtp() == null || !user.getOtp().equals(otp.trim())) {
            return OtpStatus.INVALID_OTP;
        }
        if (user.getOtpExpiry() == null || LocalDateTime.now().isAfter(user.getOtpExpiry())) {
            return OtpStatus.EXPIRED_OTP;
        }

        user.setStatus(1);
        user.setOtp(null);
        user.setOtpExpiry(null);
        userRepository.save(user);
        return OtpStatus.SUCCESS;
    }

    @Override
    public OtpStatus resendOtp(String email) {
        if (email == null || email.isBlank()) {
            return OtpStatus.USER_NOT_FOUND;
        }
        User user = findByEmail(email);
        if (user == null) {
            return OtpStatus.USER_NOT_FOUND;
        }
        if (user.getStatus() == 1) {
            return OtpStatus.ALREADY_ACTIVE;
        }

        String previousOtp = user.getOtp();
        LocalDateTime previousExpiry = user.getOtpExpiry();
        String newOtp = OtpUtil.generateOtp();
        user.setOtp(newOtp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(OtpUtil.OTP_EXPIRY_MINUTES));
        userRepository.save(user);

        try {
            emailService.sendOtpEmail(user.getEmail(), user.getFullName(), newOtp);
            return OtpStatus.SUCCESS;
        } catch (RuntimeException e) {
            log.error("Gửi lại email OTP thất bại cho {}", user.getEmail(), e);
            user.setOtp(previousOtp);
            user.setOtpExpiry(previousExpiry);
            userRepository.save(user);
            return OtpStatus.SEND_FAILED;
        }
    }

    @Override
    public Optional<User> findById(Integer id) {
        return id == null ? Optional.empty() : userRepository.findById(id);
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    public Page<User> search(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return userRepository.findAll(pageable);
        }
        return userRepository.searchByKeyword(keyword.trim(), pageable);
    }

    @Override
    public User save(User user) {
        if (user.getPassWord() != null && !user.getPassWord().isEmpty()
                && !PasswordUtil.isHashed(user.getPassWord())) {
            user.setPassWord(PasswordUtil.hashPassword(user.getPassWord()));
        }
        if (user.getCreatedDate() == null) {
            user.setCreatedDate(new Date(System.currentTimeMillis()));
        }
        return userRepository.save(user);
    }

    @Override
    public void deleteById(Integer id) {
        if (id != null) {
            userRepository.deleteById(id);
        }
    }

    @Override
    public boolean checkExistEmail(String email) {
        return email != null && !email.isBlank() && userRepository.existsByEmail(email.trim());
    }

    @Override
    public boolean checkExistUsername(String username) {
        return username != null && !username.isBlank() && userRepository.existsByUserName(username.trim());
    }

    @Override
    public boolean checkExistPhone(String phone) {
        return phone != null && !phone.isBlank() && userRepository.existsByPhone(phone.trim());
    }

    @Override
    public boolean checkExistUsernameExceptUser(String username, Integer id) {
        return username != null && !username.isBlank() && id != null
                && userRepository.existsByUserNameAndIdNot(username.trim(), id);
    }

    @Override
    public boolean checkExistEmailExceptUser(String email, Integer id) {
        return email != null && !email.isBlank() && id != null
                && userRepository.existsByEmailAndIdNot(email.trim(), id);
    }

    @Override
    public boolean checkExistPhoneExceptUser(String phone, Integer id) {
        return phone != null && !phone.isBlank() && id != null
                && userRepository.existsByPhoneAndIdNot(phone.trim(), id);
    }

    @Override
    public long count() {
        return userRepository.count();
    }
}
