package com.etharaAI.team_task_manager.service;

import com.etharaAI.team_task_manager.dto.LoginRequestDTO;
import com.etharaAI.team_task_manager.dto.LoginResponseDTO;
import com.etharaAI.team_task_manager.dto.SignupDTO;
import com.etharaAI.team_task_manager.entity.Project;
import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.exception.ProjectNotFoundException;
import com.etharaAI.team_task_manager.exception.UserAlreadyExistsException;
import com.etharaAI.team_task_manager.repository.ProjectRepository;
import com.etharaAI.team_task_manager.repository.UsersRepository;
import com.etharaAI.team_task_manager.utils.JwtUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsersRepository usersRepository;
    private final ProjectRepository projectRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final SessionService sessionService;

    //1.Signup
    @Transactional
    public Long signUp(SignupDTO signupDTO){

        String userEmail = signupDTO.getEmail();

        Users user = usersRepository.findByEmail(userEmail).orElse(null);
        if(user != null){
            throw new UserAlreadyExistsException("User with email id "+ userEmail+" alreaady exists");
        }

        user = new Users();


        user.setProject(null);
        user.setUsername(signupDTO.getUsername());
        user.setEmail(signupDTO.getEmail());
        user.setPassword(passwordEncoder.encode(signupDTO.getPassword()));

        return usersRepository.save(user).getId();
    }


    //2.Login
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO, HttpServletResponse response){
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequestDTO.getUsername(), loginRequestDTO.getPassword()));
        Users user = (Users)authentication.getPrincipal();

        if(user == null) {
            throw new UsernameNotFoundException("Username or password incorrect");
        }
        String accessToken = jwtUtils.getAccessToken(user);
        String refreshToken = jwtUtils.getRefreshToken(user);

        sessionService.createNewSession(user, refreshToken);

        ResponseCookie cookie =
                ResponseCookie.from(
                                "refresh-token",
                                refreshToken
                        )
                        .httpOnly(true)

                        // IMPORTANT
                        .secure(false)

                        // VERY IMPORTANT
                        .sameSite("Lax")

                        .path("/")

                        .maxAge(
                                7 * 24 * 60 * 60
                        )

                        .build();

        response.addHeader(
                "Set-Cookie",
                cookie.toString()
        );

        return new LoginResponseDTO(accessToken, refreshToken);
    }


    //3.Refresh
    public LoginResponseDTO refresh(String refreshToken){
        Long userId = jwtUtils.getIdFromToken(refreshToken);

        Users user = usersRepository.findById(userId).orElse(null);
        if(user == null) {
            throw new UsernameNotFoundException("Incorrect refresh token received");
        }

        String accessToken = jwtUtils.getAccessToken(user);

        sessionService.validateSession(refreshToken);

        return new LoginResponseDTO(accessToken, refreshToken);
    }

}
