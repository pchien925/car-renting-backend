package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.model.Account;
import com.base.model.Role;
import com.base.model.User;
import com.base.repository.AccountRepository;
import com.base.repository.RoleRepository;
import com.base.repository.UserRepository;
import com.base.request.auth.ChangePasswordRequest;
import com.base.request.auth.ForgetPasswordRequest;
import com.base.request.auth.RegisterRequest;
import com.base.request.auth.ResetPasswordRequest;
import com.base.service.ABasicService;
import com.base.service.AuthService;
import com.base.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl extends ABasicService implements AuthService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Override
    public void registerRenter(RegisterRequest request) {
        saveUser(request, BaseConstant.USER_KIND_RENTER);
    }

    @Override
    public void registerOwner(RegisterRequest request) {
        saveUser(request, BaseConstant.USER_KIND_OWNER);
    }

    private void saveUser(RegisterRequest request, Integer kind) {
        if (accountRepository.findFirstByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email is exists", ErrorCode.ACCOUNT_ERROR_EMAIL_EXISTS);
        }

        Role role = roleRepository.findFirstByKind(kind)
                .orElseThrow(() -> new BadRequestException("The specified user role does not exist", ErrorCode.ROLE_ERROR_NOT_FOUND));

        Account account = new Account();
        account.setPassword(passwordEncoder.encode(request.getPassword()));
        account.setEmail(request.getEmail());
        account.setUsername(request.getUserName());
        account.setIsSuperAdmin(false);
        account.setRole(role);

        User user = new User();
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setKind(kind);
        user.setAccount(account);

        userRepository.save(user);
    }

    @Override
    public void forgetPassword(ForgetPasswordRequest request) {
        Account account = accountRepository.findFirstByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Email not found.", ErrorCode.ACCOUNT_ERROR_NOT_FOUND));

//        String otp = String.valueOf((int) (Math.random() * 900000) + 100000);
//        account.setOtpCode(otp);
        account.setOtpCode("123456");
        account.setOtpExpiresAt(new Date(System.currentTimeMillis() + 5 * 60 * 1000));

        accountRepository.save(account);

//        String subject = "Mã xác thực khôi phục mật khẩu";
//        String message = "<h3>Xin chào!</h3>"
//                + "<p>Bạn đã yêu cầu khôi phục mật khẩu. Mã OTP của bạn là: "
//                + "<b style='color: blue; font-size: 20px;'>" + otp + "</b></p>"
//                + "<p>Mã này sẽ hết hạn sau 5 phút.</p>";
//
//        emailService.sendEmail(account.getEmail(), message, subject, true);
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        Account account = accountRepository.findFirstByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Email not found.", ErrorCode.ACCOUNT_ERROR_NOT_FOUND));

        if (account.getOtpCode() == null || !account.getOtpCode().equals(request.getOtp())) {
            throw new BadRequestException("Invalid OTP code.", ErrorCode.AUTH_ERROR_INVALID_OTP);
        }

        if (account.getOtpExpiresAt().before(new Date())) {
            throw new BadRequestException("OTP has expired.", ErrorCode.AUTH_ERROR_OTP_EXPIRED);
        }

        account.setPassword(passwordEncoder.encode(request.getNewPassword()));
        account.setOtpCode(null);
        account.setOtpExpiresAt(null);
        accountRepository.save(account);
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {

        Account account = accountRepository.findById(getCurrentUser())
                .orElseThrow(() -> new BadRequestException("Account not found.", ErrorCode.ACCOUNT_ERROR_NOT_FOUND));

        if (!passwordEncoder.matches(request.getOldPassword(), account.getPassword())) {
            throw new BadRequestException("Current password is incorrect.", ErrorCode.AUTH_ERROR_PASSWORD_INVALID);
        }

        if (passwordEncoder.matches(request.getNewPassword(), account.getPassword())) {
            throw new BadRequestException("New password must be different from the current password.", ErrorCode.AUTH_ERROR_NEW_PASSWORD_SAME_AS_OLD);
        }

        account.setPassword(passwordEncoder.encode(request.getNewPassword()));

        account.setOtpCode(null);
        account.setResetPwdCode(null);
        accountRepository.save(account);
    }
}
