package com.example.javaserviceproject.service.impl;

import com.example.javaserviceproject.model.dto.request.ChangePasswordRequest;
import com.example.javaserviceproject.model.dto.request.CreateAccountDTO;
import com.example.javaserviceproject.model.dto.request.UpdateUserRequestDTO;
import com.example.javaserviceproject.model.dto.response.StudentProgressDTO;
import com.example.javaserviceproject.model.entity.*;
import com.example.javaserviceproject.repository.EnrollmentRepository;
import com.example.javaserviceproject.repository.UserRepository;
import com.example.javaserviceproject.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Override
    public List<User> getAllUsers(Role role, Boolean isActive) {
        if (role != null && isActive != null) {
            return userRepository.findByRoleAndIsActive(role, isActive);
        } else if (role != null) {
            return userRepository.findByRole(role);
        } else if (isActive != null) {
            return userRepository.findByIsActive(isActive);
        } else {
            return userRepository.findAll();
        }
    }

    @Override
    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy người dùng có ID " + id));
    }

    @Override
    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng"));
    }

    @Override
    public User createUser(CreateAccountDTO request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Tên người dùng đã tồn tại");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email đã tồn tại");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFull_name(request.getFullName());
        user.setPassword_hash(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setIsActive(true);

        return userRepository.save(user);
    }

    @Override
    public User updateUserRole(Integer id, Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        if (user.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("Không thể thay đổi vai trò của người dùng ADMIN");
        }

        user.setRole(role);
        return userRepository.save(user);
    }

    @Override
    public User changeStatus(Integer id, Boolean isActive) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        if (user.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("Không thể thay đổi trạng thái của người dùng ADMIN");
        }
        user.setIsActive(isActive);
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Integer id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        if (user.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("Không thể xóa người dùng ADMIN");
        }
        userRepository.deleteById(id);
    }

    @Override
    public User updateUser(Integer targetUserId, String currentUsername, UpdateUserRequestDTO dto) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng hiện tại"));

        boolean isAdmin = currentUser.getRole().equals(Role.ADMIN);
        boolean isOwner = currentUser.getUser_id().equals(targetUserId);

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Truy cập bị từ chối");
        }

        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new EntityNotFoundException("Truy cập bị từ chối"));
        if (!user.getUsername().equals(dto.getUsername())
                && userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Tên người dùng đã được sử dụng");
        }

        if (!user.getEmail().equals(dto.getEmail())
                && userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng");
        }

        user.setUsername(dto.getUsername());
        user.setFull_name(dto.getFull_name());
        user.setEmail(dto.getEmail());

        if (isAdmin && dto.getIsActive() != null) {
            user.setIsActive(dto.getIsActive());
        }
        return userRepository.save(user);
    }

    @Override
    public void changePassword(Integer userId, ChangePasswordRequest request, User requester) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        boolean isOwner = user.getUser_id().equals(requester.getUser_id());
        boolean isAdmin = requester.getRole().equals(Role.ADMIN);

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Bạn không được phép thay đổi mật khẩu này");
        }

        if (isOwner) {
            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword_hash())) {
                throw new RuntimeException("Mật khẩu hiện tại không đúng");
            }
        }
        user.setPassword_hash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public List<StudentProgressDTO> getStudentProgress(Integer studentId) {
        User user = userRepository.findById(studentId).orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        List<Enrollments> enrollments = enrollmentRepository.findByUser(user);

        return enrollments.stream().map(e -> {
            Courses course = e.getCourse();
            List<LessonProgress> progresses = e.getLessonProgress();

            int total = course.getLessons().size();
            int completed = (int) progresses.stream().filter(LessonProgress::getIsCompleted).count();
            double percent = total == 0 ? 0.0 : (completed * 100.0) / total;

            return new StudentProgressDTO(
                    course.getId(),
                    course.getTitle(),
                    e.getEnrollmentDate(),
                    e.getCompleted_date(),
                    total,
                    completed,
                    percent
            );
        }).collect(Collectors.toList());
    }
}
