package com.example.demo.controller;

import com.example.demo.auth.AuthInterceptor;
import com.example.demo.dto.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;

public abstract class ControllerSupport {
    protected CurrentUser user(HttpServletRequest request) { return (CurrentUser) request.getAttribute(AuthInterceptor.USER_ATTRIBUTE); }
}
