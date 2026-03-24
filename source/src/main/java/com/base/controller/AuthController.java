package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.request.auth.ChangePasswordRequest;
import com.base.request.auth.ForgetPasswordRequest;
import com.base.request.auth.RegisterRequest;
import com.base.request.auth.ResetPasswordRequest;
import com.base.service.AuthService;
import com.base.service.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController extends ABasicController {
    private final AuthService authService;
    private final EmailService emailService;

    @PostMapping(value = "/register/owner", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<String> registerOwner(@Valid @RequestBody RegisterRequest request) {
        authService.registerOwner(request);
        return makeSuccessResponse("Owner account registered successfully.");
    }

    @PostMapping(value = "/register/renter", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<String> registerRenter(@Valid @RequestBody RegisterRequest request) {
        authService.registerRenter(request);
        return makeSuccessResponse("Renter account registered successfully.");
    }

    @PostMapping(value = "/forget-password", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<String> forgetPassword(@Valid @RequestBody ForgetPasswordRequest request) {
        authService.forgetPassword(request);
        return makeSuccessResponse("OTP has been sent to your email.");
    }

    @PostMapping(value = "/reset-password", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return makeSuccessResponse("Password has been reset successfully.");
    }

    @PostMapping(value = "/change-password", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<String> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return makeSuccessResponse("Password changed successfully.");
    }

    //test gửi mail
    @GetMapping("/send-mail")
    public ApiResponse<String> testSendEmail(@RequestParam String toEmail) {
        String subject = "Kiểm tra hệ thống Email";
        String content = "<h1>Chào bạn!</h1><p>Đây là email thử nghiệm từ ứng dụng Spring Boot.</p>";

        emailService.sendEmail(toEmail, content, subject, true);

        return makeSuccessResponse("Đã gửi yêu cầu gửi mail đến: " + toEmail);
    }
}
