package com.shubhpreet.DTPhysTestApplication.User.Controller;

import com.shubhpreet.DTPhysTestApplication.User.DTO.SignInRequest;
import com.shubhpreet.DTPhysTestApplication.User.DTO.SignUpRequest;
import com.shubhpreet.DTPhysTestApplication.User.DTO.UserDTO;
import com.shubhpreet.DTPhysTestApplication.User.Repository.UserRepository;
import com.shubhpreet.DTPhysTestApplication.User.Service.AuthService;
import com.shubhpreet.DTPhysTestApplication.Util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/auth")
//public class AuthController {
//
//    @Autowired
//    private AuthService authService;
//
//    @PostMapping("/signup")
//    public String register(@RequestBody SignUpRequest request) {
//        return authService.registerUser(request);
//    }
//
//    @PostMapping("/signin")
//    public String login(@RequestBody SignInRequest request) {
//        return authService.authenticateUser(request);
//    }
//
//
//}


@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/signup")
    public String register(@RequestBody SignUpRequest request) {
        return authService.registerUser(request);
    }

    @PostMapping("/signin")
    public String login(@RequestBody SignInRequest request) {
        return authService.authenticateUser(request);
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getCurrentUser(@RequestHeader("Authorization") String header) {
        try {
            String token = header.substring(7); // remove "Bearer "
            String email = jwtUtil.extractEmail(token);

            return userRepository.findByEmail(email)
                    .map(user -> ResponseEntity.ok(new UserDTO(user.getUsername(), user.getEmail())))
                    .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}

