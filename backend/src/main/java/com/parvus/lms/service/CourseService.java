package com.parvus.lms.service;

import com.parvus.lms.dto.course.CourseDto;
import com.parvus.lms.dto.course.CourseRegistrationDto;
import com.parvus.lms.entity.Course;
import com.parvus.lms.entity.Teacher;
import com.parvus.lms.mapper.CourseMapper;
import com.parvus.lms.repository.CourseRepository;
import com.parvus.lms.repository.TeacherRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;

    private final CourseMapper courseMapper;

    @Transactional
    public void registerNewCourse(CourseRegistrationDto dto) {
        Course newCourse = new Course();
        Teacher teacher = teacherRepository.findById(dto.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher з id " + dto.getTeacherId() + " не знайдено"));

        newCourse.setCourseName(dto.getCourseName());
        newCourse.setDescription(dto.getDescription());
        newCourse.setTeacher(teacher);

        courseRepository.save(newCourse);

    }

    public Page<CourseDto> getAll(Pageable pageable, String searchQuery) {
        if(searchQuery == null || searchQuery.trim().isEmpty()) {
            return courseRepository.findAll(pageable).map(courseMapper::toDto);
        }
        else {
            return courseRepository.searchCourses(pageable, searchQuery).map(courseMapper::toDto);
        }
    }

    @Transactional
    @org.springframework.cache.annotation.CacheEvict(value = "courses", key = "#course.courseId")
    public void update(CourseDto course) {
        var existingCourse = courseRepository.findById(course.getCourseId()).orElseThrow(() -> new RuntimeException(""));
        existingCourse.setCourseName(course.getCourseName());
        existingCourse.setDescription(course.getDescription());
        existingCourse.setTeacher(teacherRepository.findById(course.getTeacherId()).orElseThrow());

        courseRepository.save(existingCourse);
    }

    @Transactional
    @org.springframework.cache.annotation.CacheEvict(value = "courses", key = "#id")
    public void deleteById(int id){
        courseRepository.deleteById(id);
    }

    @org.springframework.cache.annotation.Cacheable(value = "courses", key = "#id")
    public CourseDto getById(int id) {
        return courseMapper.toDto(courseRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Курс з id " + id + " не знайдено"))
        );
    }

        public Page<CourseDto> getStudentCoursesById(int studentId, Pageable pageable) {
            return courseRepository.findStudentCoursesById(studentId, pageable).map(courseMapper::toDto);
        }

    public Page<CourseDto> getTeacherCoursesById(int teacherId, Pageable pageable) {
        return courseRepository.findTeacherCoursesById(teacherId, pageable).map(courseMapper::toDto);
    }
}
