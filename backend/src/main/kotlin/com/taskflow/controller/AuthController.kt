package com.taskflow.controller

import com.taskflow.service.AuthService
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/auth")
class AuthController(private val authService: AuthService) {

    @PostMapping("login")
    fun login(){}
}