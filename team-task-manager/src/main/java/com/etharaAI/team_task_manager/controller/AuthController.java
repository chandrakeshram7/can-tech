package com.etharaAI.team_task_manager.controller;

import com.etharaAI.team_task_manager.advices.APIResponse;
import com.etharaAI.team_task_manager.dto.LoginRequestDTO;
import com.etharaAI.team_task_manager.dto.LoginResponseDTO;
import com.etharaAI.team_task_manager.dto.SignupDTO;
import com.etharaAI.team_task_manager.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.authentication.rememberme.CookieTheftException;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    @PostMapping("/signup")
    public ResponseEntity<APIResponse<Long>> signUp(@RequestBody  SignupDTO signupDTO){
        return new ResponseEntity<>(new APIResponse<>(authService.signUp(signupDTO)), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<APIResponse<LoginResponseDTO>> login(@RequestBody LoginRequestDTO loginRequestDTO,HttpServletResponse response){
        return new ResponseEntity<>(new APIResponse<>(authService.login(loginRequestDTO, response )), HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<APIResponse<LoginResponseDTO>> refresh(HttpServletRequest request){
        Cookie []cookies = request.getCookies();
        Cookie cookie = Arrays.stream(cookies).filter(cookie1 -> cookie1.getName().equals("refresh-token")).findFirst().orElseThrow(()-> new CookieTheftException("Refresh cookie not found in the request"));
        String token = cookie.getValue();
        return new ResponseEntity<>(new APIResponse<>(authService.refresh(token)), HttpStatus.OK);
    }
}
