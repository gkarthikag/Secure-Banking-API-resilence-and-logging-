package com.example.bank.service;

import com.example.bank.model.User;
import com.example.bank.model.Account;
import com.example.bank.repository.UserRepository;
import com.example.bank.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User register(String username, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("username already exists");
        }
        String encoded = passwordEncoder.encode(rawPassword);
        User user = User.builder()
                .username(username)
                .password(encoded)
                .build();
        user = userRepository.save(user);

        Account account = Account.builder()
                .username(username)
                .balance(BigDecimal.valueOf(0))
                .user(user)
                .build();
        accountRepository.save(account);
        user.setAccount(account);
        return user;
    }

    public User findByUsername(String username){
        return userRepository.findByUsername(username).orElse(null);
    }

    public boolean checkCredentials(String username, String rawPassword) {
        return userRepository.findByUsername(username)
                .map(u -> passwordEncoder.matches(rawPassword, u.getPassword()))
                .orElse(false);
    }
}
