package com.base.service;

import com.base.constant.BaseConstant;
import com.base.jwt.UserBaseJwt;
import com.base.service.impl.UserDetailServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public abstract class ABasicService {
    @Autowired
    private UserDetailServiceImpl userService;

    public long getCurrentUser() {
        UserBaseJwt userBaseJwt = userService.getAddInfoFromToken();
        return userBaseJwt != null ? userBaseJwt.getAccountId() : -1L;
    }

    public long getTokenId() {
        UserBaseJwt userBaseJwt = userService.getAddInfoFromToken();
        return userBaseJwt != null ? userBaseJwt.getTokenId() : -1L;
    }

    public UserBaseJwt getSessionFromToken() {
        return userService.getAddInfoFromToken();
    }

    public boolean isSuperAdmin() {
        UserBaseJwt userBaseJwt = userService.getAddInfoFromToken();
        if (userBaseJwt != null) {
            return userBaseJwt.getIsSuperAdmin();
        }
        return false;
    }

    public boolean isAdmin() {
        UserBaseJwt userBaseJwt = getSessionFromToken();
        if (userBaseJwt != null) {
            return BaseConstant.USER_KIND_ADMIN.equals(userBaseJwt.getUserKind());
        }
        return false;
    }

    public boolean isStaff() {
        UserBaseJwt userBaseJwt = getSessionFromToken();
        if (userBaseJwt != null) {
            return BaseConstant.USER_KIND_STAFF.equals(userBaseJwt.getUserKind());
        }
        return false;
    }

    public boolean isOwner() {
        UserBaseJwt userBaseJwt = getSessionFromToken();
        if (userBaseJwt != null) {
            return BaseConstant.USER_KIND_OWNER.equals(userBaseJwt.getUserKind());
        }
        return false;
    }

    public boolean isRenter() {
        UserBaseJwt userBaseJwt = getSessionFromToken();
        if (userBaseJwt != null) {
            return BaseConstant.USER_KIND_RENTER.equals(userBaseJwt.getUserKind());
        }
        return false;
    }

    public String getCurrentToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            Object credentials = jwtAuthentication.getCredentials();
            if (credentials instanceof Jwt jwt) {
                return jwt.getTokenValue();
            }
        }
        return null;
    }
}