package com.connellboyce.authhub.service;

import com.connellboyce.authhub.model.dao.CBUser;
import com.connellboyce.authhub.repository.UserRepository;
import com.connellboyce.authhub.util.CBRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public UserDetails createUser(String username, String password, String email, String firstName, String lastName) throws IllegalArgumentException {
		Assert.hasText(username, "Username is required");
		Assert.hasText(password, "Password is required");
		Assert.hasText(email, "Email is required");
		Assert.hasText(firstName, "First name is required");
		Assert.hasText(lastName, "Last name is required");
		String id = String.valueOf(UUID.randomUUID());
		CBUser newUser = new CBUser(
				id,
				username,
				passwordEncoder.encode(password),
				Set.of(CBRole.ROLE_USER.withoutPrefix()),
				email,
				firstName,
				lastName
		);
		userRepository.findById(id).ifPresent(existingUser -> {
			throw new IllegalArgumentException("User ID already exists");
		});
		userRepository.findByUsername(username).ifPresent(existingUser -> {
			throw new IllegalArgumentException("Username already exists");
		});
		userRepository.findByEmail(email).ifPresent(existingUser -> {
			throw new IllegalArgumentException("Email already exists");
		});

		userRepository.save(newUser);

		return new User(newUser.getUsername(), newUser.getPassword(), newUser.getRoles().stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList()));

	}

	public CBUser getCBUserByUsername(String username) {
		return userRepository.findByUsername(username).orElse(null);
	}
}
