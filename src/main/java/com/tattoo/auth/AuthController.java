package com.tattoo.auth;

import com.tattoo.model.UserAccount;
import com.tattoo.repository.UserAccountRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class AuthController {
    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserAccountRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/")
    public String home() {
        return "forward:/index.html";
    }

    @GetMapping("/login")
    public String login() { return "forward:/login.html"; }

    @GetMapping("/register")
    public String register() { return "forward:/register.html"; }

    @PostMapping("/register")
    public RedirectView createUser(@RequestParam String username,
                                   @RequestParam String password) {
        if (username == null || username.isBlank() || password == null || password.length() < 4) {
            return new RedirectView("/register.html?error=invalid");
        }
        if (repository.existsByUsername(username)) {
            return new RedirectView("/register.html?error=exists");
        }
        repository.save(new UserAccount(username.trim(), passwordEncoder.encode(password), "USER"));
        return new RedirectView("/login?registered");
    }

    @GetMapping("/user/home")
    @ResponseBody
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public String userHome() {
        return "<html><head><meta charset='UTF-8'><title>Личный кабинет — БыдLine</title><link rel='stylesheet' href='/style.css'></head>" +
                "<body class='auth-page'><main class='auth-card'><a class='logo auth-logo' href='/'>Быд<span>Line</span></a>" +
                "<p class='eyebrow dark'>ЛИЧНЫЙ КАБИНЕТ</p><h1>Привет!</h1>" +
                "<p>Доступно пользователям и администраторам.</p>" +
                "<div class='auth-links'><a href='/'>← Вернуться на сайт</a><a href='/swagger-ui.html'>Документация API</a></div>" +
                "<form method='post' action='/logout'><button class='button' type='submit'>Выйти</button></form>" +
                "</main></body></html>";
    }

    @GetMapping("/admin/home")
    @ResponseBody
    @PreAuthorize("hasRole('ADMIN')")
    public String adminHome() {
        return "<html><head><meta charset='UTF-8'><title>Администратор — БыдLine</title><link rel='stylesheet' href='/style.css'></head>" +
                "<body class='auth-page'><main class='auth-card'><a class='logo auth-logo' href='/'>Быд<span>Line</span></a>" +
                "<p class='eyebrow dark'>ПАНЕЛЬ АДМИНИСТРАТОРА</p><h1>Управление салоном.</h1>" +
                "<p>Этот раздел доступен только роли ADMIN.</p>" +
                "<div class='auth-links'><a href='/'>← Вернуться на сайт</a><a href='/swagger-ui.html'>Документация API</a></div>" +
                "<form method='post' action='/logout'><button class='button' type='submit'>Выйти</button></form>" +
                "</main></body></html>";
    }
}
