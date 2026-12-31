package com.ecom.security;

import com.ecom.entity.User;

/**
 * JWT se nikla logged-in user. Controllers me @AuthenticationPrincipal se milta hai.
 */
public record AuthUser(Long id, String email, Long roleId) {

    public boolean isAdmin() {
        return roleId != null && roleId == User.ROLE_ADMIN;
    }
}
