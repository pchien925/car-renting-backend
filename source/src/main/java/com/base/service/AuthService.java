package com.base.service;

import com.base.request.auth.ChangePasswordRequest;
import com.base.request.auth.ForgetPasswordRequest;
import com.base.request.auth.RegisterRequest;
import com.base.request.auth.ResetPasswordRequest;

public interface AuthService {
    void registerRenter(RegisterRequest request);

    void registerOwner(RegisterRequest request);

    void forgetPassword(ForgetPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    void changePassword(ChangePasswordRequest request);
}
