package com.shubhpreet.DTPhysTestApplication.User.Service;

import com.shubhpreet.DTPhysTestApplication.User.DTO.SignInRequest;
import com.shubhpreet.DTPhysTestApplication.User.DTO.SignUpRequest;
import com.shubhpreet.DTPhysTestApplication.User.Entity.User;
import com.shubhpreet.DTPhysTestApplication.User.Repository.UserRepository;
import com.shubhpreet.DTPhysTestApplication.Util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public String registerUser(SignUpRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return "Email already exists";
        }

        User user = new User();
        user.setUsername(signUpRequest.getUsername());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));

        userRepository.save(user);
        return "User registered successfully";
    }


    public String authenticateUser(SignInRequest request) {
        return userRepository.findByEmail(request.getEmail())
                .filter(user -> passwordEncoder.matches(request.getPassword(), user.getPassword()))
                .map(user -> jwtUtil.generateToken(user.getEmail()))
                .orElse("Invalid email or password");
    }
}