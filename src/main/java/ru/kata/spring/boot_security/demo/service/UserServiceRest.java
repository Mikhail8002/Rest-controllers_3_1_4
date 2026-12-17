package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.DTO.UserDTO;
import ru.kata.spring.boot_security.demo.entity.Role;
import ru.kata.spring.boot_security.demo.entity.User;

import java.util.List;

public interface UserServiceRest {
    User findByUsername(String username);
    List<User> findAll();
    User findById(Long id);
    List<Role> findAllRoles();
    User createUserFromDTO(UserDTO userDTO);
    User updateUserFromDTO(Long id, UserDTO userDTO);
    void delete(Long id);
    void deleteUserSafely(Long id, String currentUsername);
}
