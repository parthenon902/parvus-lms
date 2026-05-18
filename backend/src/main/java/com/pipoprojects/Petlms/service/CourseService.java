package com.pipoprojects.Petlms.service;

import com.pipoprojects.Petlms.dto.course.CourseDto;
import com.pipoprojects.Petlms.dto.course.CourseRegistrationDto;
import com.pipoprojects.Petlms.entity.Course;
import com.pipoprojects.Petlms.entity.Teacher;
import com.pipoprojects.Petlms.mapper.CourseMapper;
import com.pipoprojects.Petlms.repository.CourseRepository;
import com.pipoprojects.Petlms.repository.TeacherRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
    public void update(CourseDto course) {
        var existingCourse = courseRepository.findById(course.getCourseId()).orElseThrow(() -> new RuntimeException(""));
        existingCourse.setCourseName(course.getCourseName());
        existingCourse.setDescription(course.getDescription());
        existingCourse.setTeacher(teacherRepository.findById(course.getTeacherId()).orElseThrow());

        courseRepository.save(existingCourse);
    }

    @Transactional
    public void deleteById(int id){
        courseRepository.deleteById(id);
    }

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
