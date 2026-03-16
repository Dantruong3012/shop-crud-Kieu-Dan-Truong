package com.dantruong.shopcrud.service.authentication;

import com.dantruong.shopcrud.dto.RegisterRequest;
import com.dantruong.shopcrud.entity.Role;
import com.dantruong.shopcrud.entity.User;
import com.dantruong.shopcrud.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterUser {
    private final UserRepository userRepository;
    private  final PasswordEncoder passwordEncoder;
    @Transactional
    public void register(RegisterRequest registerRequest){
        if (!registerRequest.getPwd().equals(registerRequest.getConfirmPwd())){
            throw new IllegalArgumentException("The password doesn't match");
        }

        if (userRepository.existsUsersByUserName(registerRequest.getUserName())){
            throw  new IllegalArgumentException("This email is already exists !");
        }

        User user = new User();
        user.setUserName(registerRequest.getUserName());
        user.setPwd(passwordEncoder.encode(registerRequest.getPwd()));
        user.setBirthday(registerRequest.getBirthday());
        user.setCity(registerRequest.getCity());
        Role  defaultRole = new Role();
        defaultRole.setRoleName(com.dantruong.shopcrud.enums.Role.USER.name());

        user.addRole(defaultRole);
        userRepository.save(user);
    }
}
