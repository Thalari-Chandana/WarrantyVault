
package com.warrantyvault.controller;

import com.warrantyvault.dto.AuthResponse;
import com.warrantyvault.dto.LoginRequest;
import com.warrantyvault.dto.RegisterRequest;
import com.warrantyvault.entity.User;
import com.warrantyvault.repository.UserRepository;
import com.warrantyvault.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import javax.security.sasl.AuthenticationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(
            UserService userService,
            UserRepository userRepository,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository) {

        this.userService = userService;
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest request) {

        User user = userService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Registration successful. User ID: " + user.getId());
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) throws AuthenticationException {

        Authentication authentication =
		        authenticationManager.authenticate(
		                new UsernamePasswordAuthenticationToken(
		                        request.getEmail(),
		                        request.getPassword()
		                )
		        );

		SecurityContext context =
		        SecurityContextHolder.createEmptyContext();

		context.setAuthentication(authentication);

		SecurityContextHolder.setContext(context);

		securityContextRepository.saveContext(
		        context, httpRequest, httpResponse);

		User user = userRepository.findByEmail(request.getEmail())
		        .orElseThrow(() ->
		                new RuntimeException("User not found"));

		AuthResponse response = new AuthResponse();

		response.setUserId(user.getId());
		response.setFullName(user.getFullName());
		response.setEmail(user.getEmail());
		response.setMessage("Login successful");

		return ResponseEntity.ok(response);
    }

    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) {

        new SecurityContextLogoutHandler()
                .logout(request, response, authentication);

        return ResponseEntity.ok("Logged out successfully");
    }
}
