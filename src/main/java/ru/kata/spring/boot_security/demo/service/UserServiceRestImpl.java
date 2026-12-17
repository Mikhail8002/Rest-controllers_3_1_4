package ru.kata.spring.boot_security.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.kata.spring.boot_security.demo.DTO.UserDTO;
import ru.kata.spring.boot_security.demo.Exception.SelfDeleteException;
import ru.kata.spring.boot_security.demo.Exception.UserAlreadyExistsException;
import ru.kata.spring.boot_security.demo.Exception.UserNotFoundException;
import ru.kata.spring.boot_security.demo.entity.Role;
import ru.kata.spring.boot_security.demo.entity.User;
import ru.kata.spring.boot_security.demo.repositories.RoleRepository;
import ru.kata.spring.boot_security.demo.repositories.UserRepository;

import javax.transaction.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserServiceRestImpl implements UserServiceRest{

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Autowired
    public UserServiceRestImpl(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional
    public List<User> findAll() {
        return userRepository.findAll();
    }



    @Override
    @Transactional
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public List<Role> findAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional
    public User createUserFromDTO(UserDTO userDTO) {
        if (findByUsername(userDTO.getUsername()) != null) {
            throw new UserAlreadyExistsException(
                    "Пользователь с таким именем уже существует");
        }
        User user = new User();
        applyDto(user, userDTO, true);
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User updateUserFromDTO(Long id, UserDTO userDTO) {
        User existingUser = findById(id);
        if (existingUser == null) {
            throw new UserNotFoundException("Пользователь с id=" + id + " не найден");
        }

        if (!existingUser.getUsername().equals(userDTO.getUsername())
                && findByUsername(userDTO.getUsername()) != null) {
            throw new UserAlreadyExistsException(
                    "Пользователь с таким именем уже существует");
        }

        applyDto(existingUser, userDTO, false);
        return userRepository.save(existingUser);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteUserSafely(Long id, String currentUsername) {
        User user = findById(id);
        if (user == null) {
            throw new UserNotFoundException("Пользователь с id=" + id + " не найден");
        }
        if (user.getUsername().equals(currentUsername)) {
            throw new SelfDeleteException("Нельзя удалить самого себя");
        }
        delete(id);
    }

    private void applyDto(User user, UserDTO dto, boolean isNew) {
        user.setUsername(dto.getUsername());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setAge(dto.getAge());
        user.setEmail(dto.getEmail());



        Set<Role> roles = new HashSet<>();
        if (dto.getRoleIds() != null) {
            for (Long roleId : dto.getRoleIds()) {
                Role role = roleRepository.findById(roleId)
                        .orElseThrow(() -> new RuntimeException("Роль не найдена: " + roleId));
                roles.add(role);
            }
        }
        user.setRoles(roles);
    }
}
