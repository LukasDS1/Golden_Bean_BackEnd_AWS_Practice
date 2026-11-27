package com.github.register_service.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.github.register_service.exception.ApiException;
import com.github.register_service.model.Rol;
import com.github.register_service.model.User;
import com.github.register_service.repository.RolRepository;
import com.github.register_service.repository.UserRepository;
import com.github.register_service.request.RegisterRequest;
import com.github.register_service.request.RegisterResponse;
import com.github.register_service.request.UserResponseDTO;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RolRepository rolRepository;


   public RegisterResponse registerUser(RegisterRequest request) {

    String username = request.getUsername() == null ? "" : request.getUsername().trim();
    String email = request.getEmail() == null ? "" : request.getEmail().trim();
    String password = request.getPassword();

    if (username.isEmpty() || email.isEmpty() || password == null || password.isBlank()) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Usuario, correo y contraseña son obligatorios");
    }
    if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "El correo electrónico no es válido");
    }
    if (userRepository.existsByUsername(username)) {
        throw new ApiException(HttpStatus.CONFLICT, "El nombre de usuario ya está en uso");
    }
    if (userRepository.existsByEmail(email)) {
        throw new ApiException(HttpStatus.CONFLICT, "El correo electrónico ya está registrado");
    }

    Rol rol = rolRepository.findById(2L)
            .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

    User user = User.builder()
            .email(email)
            .username(username)
            .password(passwordEncoder.encode(password))
            .rol(rol)
            .build();

    userRepository.save(user);

    return RegisterResponse.builder()
            .message("Usuario registrado correctamente")
            .status(201).count(1)
            .build();
}


    public void deleteUserById(Long userId){
        userRepository.deleteById(userId);
    }


    public UserResponseDTO getUserByUsername(String username) {
    User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

    UserResponseDTO dto = new UserResponseDTO();
    dto.setUsername(user.getUsername());
    dto.setEmail(user.getEmail());
    dto.setPassword(user.getPassword());
    dto.setRole(user.getRol().getNombre()); 

    return dto;
}


    

}
