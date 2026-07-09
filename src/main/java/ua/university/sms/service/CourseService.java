package ua.university.sms.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.university.sms.exception.NotFoundException;
import ua.university.sms.model.dto.DtoMapper;
import ua.university.sms.model.dto.CourseDtos.CourseRequest;
import ua.university.sms.model.dto.CourseDtos.CourseResponse;
import ua.university.sms.model.entity.Course;
import ua.university.sms.model.entity.Teacher;
import ua.university.sms.repository.CourseRepository;
import ua.university.sms.repository.TeacherRepository;

import java.util.List;

@Service
@Transactional
public class CourseService {

    private final CourseRepository repository;
    private final TeacherRepository teacherRepository;

    public CourseService(CourseRepository repository, TeacherRepository teacherRepository) {
        this.repository = repository;
        this.teacherRepository = teacherRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findAll() {
        return DtoMapper.toCourseResponse(repository.findAll());
    }

    /** Фільтр курсів за викладачем і/або кількістю кредитів. */
    @Transactional(readOnly = true)
    public List<CourseResponse> findByFilters(Long teacherId, Integer credits) {
        List<Course> courses;
        if (teacherId != null && credits != null) {
            courses = repository.findByTeacherIdAndCredits(teacherId, credits);
        } else if (teacherId != null) {
            courses = repository.findByTeacherId(teacherId);
        } else if (credits != null) {
            courses = repository.findByCredits(credits);
        } else {
            courses = repository.findAll();
        }
        return DtoMapper.toCourseResponse(courses);
    }

    @Transactional(readOnly = true)
    public CourseResponse getById(Long id) {
        return DtoMapper.toResponse(requireCourse(id));
    }

    public CourseResponse create(CourseRequest request) {
        Course course = new Course();
        applyRequest(course, request);
        return DtoMapper.toResponse(repository.save(course));
    }

    public CourseResponse update(Long id, CourseRequest request) {
        Course course = requireCourse(id);
        applyRequest(course, request);
        return DtoMapper.toResponse(repository.save(course));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Course", id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Course getEntityById(Long id) {
        return requireCourse(id);
    }

    private Course requireCourse(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course", id));
    }

    private void applyRequest(Course course, CourseRequest r) {
        course.setName(r.name());
        course.setCredits(r.credits());
        course.setDescription(r.description());
        Teacher teacher = teacherRepository.findById(r.teacherId())
                .orElseThrow(() -> new NotFoundException("Teacher", r.teacherId()));
        course.setTeacher(teacher);
    }
}
