package com.example.javaserviceproject.service.impl;

import com.example.javaserviceproject.model.dto.request.CourseRequestDTO;
import com.example.javaserviceproject.model.dto.request.CourseUpdateDTO;
import com.example.javaserviceproject.model.dto.request.LessonRequestDTO;
import com.example.javaserviceproject.model.dto.response.*;
import com.example.javaserviceproject.model.entity.*;
import com.example.javaserviceproject.repository.CourseRepository;
import com.example.javaserviceproject.repository.LessonRepository;
import com.example.javaserviceproject.repository.UserRepository;
import com.example.javaserviceproject.service.CourseService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Override
    public List<Courses> getAllCourses(StatusCourse status) {
        if (status != null) {
            return courseRepository.findByStatus(status);
        }
        return courseRepository.findAll();
    }

    @Override
    public Courses getCourseById(Integer id) {
        Courses courses = courseRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Không tìm thấy khóa học"));
        if (courses.getStatus().equals(StatusCourse.PUBLISHED)) {
            return courses;
        }else {
            throw new NoSuchElementException("Không tìm thấy khóa học");
        }
    }

    @Override
    public Courses createCourse(CourseRequestDTO request) {
        User teacher = userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy giáo viên"));
        if (!teacher.getRole().equals(Role.TEACHER)){
            throw new RuntimeException("Người dùng không phải là giáo viên");
        }
        Courses course = new Courses();
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setDuration_hours(request.getDurationHours());
        course.setUser(teacher);
        course.setStatus(StatusCourse.DRAFT);
        return courseRepository.save(course);
    }

    @Override
    public Courses updateCourse(Integer courseId, CourseUpdateDTO request) {
        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));

        if (request.getTeacherId() != null) {
            User teacher = userRepository.findById(request.getTeacherId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));

            if (!teacher.getRole().equals(Role.TEACHER)){
                throw new RuntimeException("Người dùng không phải là giáo viên");
            }
            course.setUser(teacher);
        }

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setDuration_hours(request.getDurationHours());

        return courseRepository.save(course);
    }

    @Override
    public Courses updateStatus(Integer courseId, StatusCourse status) {
        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
        course.setStatus(status);
        return courseRepository.save(course);
    }

    @Override
    public void deleteCourse(Integer courseId) {
        Courses course = courseRepository.findById(courseId).orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học cần xóa!"));
        if(course.getLessons().isEmpty()){
            courseRepository.delete(course);
        }else {
            throw new RuntimeException("Khóa học đã tồn tại bài học không thể xóa!");
        }

    }

    @Override
    public List<LessonResponse> listLessonsByCourseId(Integer courseId) {
        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));

        List<LessonResponse> lessonResponses = course.getLessons().stream()
                .filter(Lessons::getIs_published)
                .map(lesson -> new LessonResponse(
                        lesson.getLesson_id(),
                        lesson.getTitle(),
                        lesson.getContent_url(),
                        lesson.getText_content(),
                        lesson.getOrder_index()
                ))
                .collect(Collectors.toList());
        return lessonResponses;
    }


    @Override
    public Lessons insertLesson(Integer courseId, LessonRequestDTO requestDTO) {
        Lessons lesson = new Lessons();
        Courses course = courseRepository.findById(courseId).orElseThrow(() -> new NoSuchElementException("Không tìm thấy giáo viên"));
        lesson.setCourse(course);
        lesson.setTitle(requestDTO.getTitle());
        lesson.setContent_url(requestDTO.getContent_url());
        lesson.setText_content(requestDTO.getText_content());
        lesson.setOrder_index(requestDTO.getOrder_index());
        return lessonRepository.save(lesson);
    }

    @Override
    public List<Courses> searchCourses(String keyword) {
        return courseRepository.searchByKeyword(keyword);
    }

    @Override
    public List<CourseResponse> filterCourses(StatusCourse status, String search, Integer teacherId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        List<Courses> courses = new ArrayList<>();
        if(user.getRole().equals(Role.ADMIN)){
            courses = courseRepository.findAll();
            if (search != null && !search.isBlank()) {
                courses = courseRepository.searchByKeyword(search);
            }
            if (teacherId != null) {
                User teacher = userRepository.findById(teacherId).orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
                if (teacher.getRole().equals(Role.TEACHER)) {
                    courses = courseRepository.findCoursesByUser(teacher);
                }else{
                    throw new RuntimeException("Người dùng không phải là giáo viên");
                }
            }
            if (status != null) {
                courses = courseRepository.findByStatus(status);
            }
            return courses.stream().map(c -> new CourseResponse(
                    c.getId(),
                    c.getTitle(),
                    c.getDescription(),
                    c.getUser().getFull_name(),
                    c.getPrice(),
                    c.getDuration_hours(),
                    c.getStatus()
            )).collect(Collectors.toList());
        }else {
            courses = courseRepository.findByStatus(StatusCourse.PUBLISHED);
            if (search != null && !search.isBlank()) {
                courses = courseRepository.searchByKeyword(search);
            }
            if (teacherId != null) {
                User teacher = userRepository.findById(teacherId).orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));
                if (teacher.getRole().equals(Role.TEACHER)) {
                    courses = courseRepository.findCoursesByUser(teacher);
                }else{
                    throw new RuntimeException("Người dùng không phải là giáo viên");
                }
            }
            if (status != null) {
                throw new RuntimeException("Bạn không có quyền truy cập");
            }
            return courses.stream().map(c -> new CourseResponse(
                    c.getId(),
                    c.getTitle(),
                    c.getDescription(),
                    c.getUser().getFull_name(),
                    c.getPrice(),
                    c.getDuration_hours(),
                    c.getStatus()
            )).collect(Collectors.toList());
        }
    }

    @Override
    public List<TopCourseDTO> getTopCourses(int limit) {
        List<Courses> courses = courseRepository.findTopCoursesByEnrollment(limit);

        return courses.stream()
                .map(c -> new TopCourseDTO(
                        c.getId(),
                        c.getTitle(),
                        c.getUser().getFull_name(),
                        c.getEnrollments().size()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<TeacherCourseOverviewDTO> getTeacherCoursesOverview(Integer teacherId) {
        User user = userRepository.findById(teacherId).orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        if(!user.getRole().equals(Role.TEACHER)){
                throw new RuntimeException("Người dùng không phải là giáo viên");
        }
        List<Courses> courses = courseRepository.findCoursesByUser(user);
        return courses.stream().map(course -> {
            int totalEnrollments = course.getEnrollments() != null ? course.getEnrollments().size() : 0;
            int totalLessons = course.getLessons() != null ? course.getLessons().size() : 0;

            double avgRating = 0.0;
            if (course.getReviews() != null && !course.getReviews().isEmpty()) {
                avgRating = course.getReviews().stream()
                        .mapToDouble(r -> r.getRating())
                        .average()
                        .orElse(0.0);
            }

            return new TeacherCourseOverviewDTO(
                    course.getId(),
                    course.getTitle(),
                    course.getStatus().name(),
                    course.getCreated_at(),
                    totalEnrollments,
                    totalLessons,
                    avgRating
            );
        }).collect(Collectors.toList());
    }

    @Override
    public CourseInfoResponse findInfoCourses(Integer courseId) {
        Courses courses = courseRepository.findById(courseId).orElseThrow(() -> new NoSuchElementException("Không tim thấy khóa học"));
        CourseInfoResponse response = new CourseInfoResponse();
        response.setId(courses.getId());
        response.setTitle(courses.getTitle());
        response.setDescription(courses.getDescription());
        response.setTeacher(courses.getUser().getFull_name());
        response.setPrice(courses.getPrice());
        response.setDuration(courses.getDuration_hours());
        response.setStatus(courses.getStatus());
        List<LessonInCourseResponse> lessonResponses = courses.getLessons().stream()
                .filter(Lessons::getIs_published)
                .map(lesson -> {
                    LessonInCourseResponse dto = new LessonInCourseResponse();
                    dto.setLessonId(lesson.getLesson_id());
                    dto.setTitle(lesson.getTitle());
                    dto.setContent_url(lesson.getContent_url());
                    dto.setText_content(lesson.getText_content());
                    dto.setOrder_index(lesson.getOrder_index());
                    return dto;
                })
                .toList();

        response.setLessons(lessonResponses);
        return response;
    }
}