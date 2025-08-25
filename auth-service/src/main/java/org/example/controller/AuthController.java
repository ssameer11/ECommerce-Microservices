package org.example.controller;

import org.example.config.JwtUtil;
import org.example.entity.User;
import org.example.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                          AuthService authService,
                          JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/login")
    public String showLoginPage(@RequestParam(value = "redirect", required = false) String redirect, Model model) {
        // Decode the redirect parameter if it exists
        if (redirect != null && !redirect.isEmpty()) {
            try {
                redirect = URLDecoder.decode(redirect, StandardCharsets.UTF_8.toString());
            } catch (Exception e) {
                // If decoding fails, set redirect to empty string
                redirect = "";
            }
        }
        model.addAttribute("redirect", redirect);
        return "login";
    }

    @GetMapping("/signup")
    public String showSignupPage(@RequestParam(value = "redirect", required = false) String redirect, Model model) {
        // Decode the redirect parameter if it exists
        if (redirect != null && !redirect.isEmpty()) {
            try {
                redirect = URLDecoder.decode(redirect, StandardCharsets.UTF_8.toString());
            } catch (Exception e) {
                // If decoding fails, set redirect to empty string
                redirect = "";
            }
        }
        model.addAttribute("redirect", redirect);
        return "signup";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam String password,
                               @RequestParam(value = "redirect", required = false) String redirect,
                               HttpServletResponse response,
                               Model model) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);

            // Set JWT token as HTTP-only cookie
            Cookie jwtCookie = new Cookie("jwt", token);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false); // Set to true in production with HTTPS
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge((int) (jwtUtil.getExpiration() / 1000)); // Convert ms to seconds
            response.addCookie(jwtCookie);

            // Redirect to the original URL or home page
            if (redirect != null && !redirect.isEmpty()) {
                return "redirect:" + redirect;
            } else {
                return "redirect:/";
            }
        } catch (AuthenticationException e) {
            model.addAttribute("error", "Invalid credentials");
            model.addAttribute("redirect", redirect);
            return "login";
        }
    }

    @PostMapping("/signup")
    public String processSignup(@RequestParam String username,
                                @RequestParam String password,
                                @RequestParam String role,
                                @RequestParam(value = "redirect", required = false) String redirect,
                                HttpServletResponse response,
                                Model model) {
        try {
            User user = authService.signup(username, password, role);

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
            // Auto-login after signup
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);

            // Set JWT token as HTTP-only cookie
            Cookie jwtCookie = new Cookie("jwt", token);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false);
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge((int) (jwtUtil.getExpiration() / 1000));
            response.addCookie(jwtCookie);

            // Redirect to the original URL or home page
            if (redirect != null && !redirect.isEmpty()) {
                return "redirect:" + redirect;
            } else {
                model.addAttribute("message", "Account created successfully");
                return "redirect:/";
            }
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            model.addAttribute("redirect", redirect);
            return "signup";
        }
    }
}