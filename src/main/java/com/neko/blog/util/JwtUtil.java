package com.neko.blog.util;

import jakarta.servlet.http.HttpServletRequest;

public class JwtUtil {
    
    public static String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}

