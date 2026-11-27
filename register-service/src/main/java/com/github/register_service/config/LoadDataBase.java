package com.github.register_service.config;

import java.util.ArrayList;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.github.register_service.model.Rol;
import com.github.register_service.model.User;
import com.github.register_service.repository.RolRepository;
import com.github.register_service.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class LoadDataBase {

    @Bean
    CommandLineRunner initDatabase(RolRepository rolRepository, UserRepository userRepository){
        return args->{

              PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
              
            if(rolRepository.count() == 0  && userRepository.count() == 0){
                Rol admin = new Rol(null,"ADMIN",new ArrayList<>());
                rolRepository.save(admin);

                Rol Usuario = new Rol(null, "USER", new ArrayList<>());
                rolRepository.save(Usuario);

                
                User ADM = new User(null,"admin@gmail.com","AdminUser12#","admin",admin);
                
                String encoded = passwordEncoder.encode(ADM.getPassword());  
                ADM.setPassword(encoded);
                userRepository.save(ADM);


                // Orden del constructor: (id, email, password, username, rol).
                // Antes estaba como ("user", "pass", "UserPass12#") => email="user",
                // password="pass", username="UserPass12#" (desordenado).
                User USR = new User(null,"user@gmail.com","UserPass12#","user",Usuario);
                String encoded2 = passwordEncoder.encode(USR.getPassword());
                USR.setPassword(encoded2);
                userRepository.save(USR);
            }else{
                System.out.println("Datos ya existen. No se cargaron.");
            }
        };
    }
    

}