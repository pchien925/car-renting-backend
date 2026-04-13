package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.jwt.UserBaseJwt;
import com.base.model.Account;
import com.base.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Transactional
@Service(value = "userService")
@RequiredArgsConstructor
@Slf4j
public class UserDetailServiceImpl implements UserDetailsService {
    private final AccountRepository accountRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findFirstByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid username or password!"));

        boolean enabled = true;
        if (!Objects.equals(account.getStatus(), BaseConstant.STATUS_ACTIVE)){
            log.error("User had been locked!");
            enabled = false;
        }

        Set<GrantedAuthority> grantedAuthorities = getGrantedAuthorities(account);
        return new User(account.getUsername(), account.getPassword(), enabled, true, true, true, grantedAuthorities);
    }

    public UserDetails loadUserByEmail(String email) throws UsernameNotFoundException {
        Account account = accountRepository.findFirstByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password!"));

        boolean enabled = true;
        if (!Objects.equals(account.getStatus(), BaseConstant.STATUS_ACTIVE)){
            log.error("User had been locked!");
            enabled = false;
        }

        Set<GrantedAuthority> grantedAuthorities = getGrantedAuthorities(account);
        return new User(account.getEmail(), account.getPassword(), enabled, true, true, true, grantedAuthorities);
    }

    private Set<GrantedAuthority> getGrantedAuthorities(Account account){
        List<String> roles = new ArrayList<>();
        account.getRole().getPermissions().stream()
                .filter(p -> p.getPCode() != null)
                .forEach(p -> roles.add(p.getPCode()));
        log.debug("Roles: {}", roles);

        return roles.stream().map(role -> new SimpleGrantedAuthority(role.toUpperCase())).collect(Collectors.toSet());
    }

    public UserBaseJwt getAddInfoFromToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            Jwt jwt = (Jwt) jwtAuthentication.getCredentials();
            if (jwt != null) {
                String encodedData = jwt.getClaimAsString("additional_info");
                if (encodedData != null && !encodedData.isEmpty()) {
                    return UserBaseJwt.decode(encodedData);
                }
            }
        }
        return null;
    }
}
