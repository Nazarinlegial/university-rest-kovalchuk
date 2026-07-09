package ua.university.sms.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.university.sms.exception.NotFoundException;
import ua.university.sms.model.dto.DtoMapper;
import ua.university.sms.model.dto.TeacherDtos.TeacherRequest;
import ua.university.sms.model.dto.TeacherDtos.TeacherResponse;
import ua.university.sms.model.entity.Teacher;
import ua.university.sms.repository.TeacherRepository;

import java.util.List;

@Service
@Transactional
public class TeacherService {

    private final TeacherRepository repository;

    public TeacherService(TeacherRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TeacherResponse> findAll() {
        return DtoMapper.toTeacherResponse(repository.findAll());
    }

    @Transactional(readOnly = true)
    public TeacherResponse getById(Long id) {
        return DtoMapper.toResponse(requireTeacher(id));
    }

    public TeacherResponse create(TeacherRequest request) {
        Teacher teacher = new Teacher();
        applyRequest(teacher, request);
        return DtoMapper.toResponse(repository.save(teacher));
    }

    public TeacherResponse update(Long id, TeacherRequest request) {
        Teacher teacher = requireTeacher(id);
        applyRequest(teacher, request);
        return DtoMapper.toResponse(repository.save(teacher));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Teacher", id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Teacher getEntityById(Long id) {
        return requireTeacher(id);
    }

    private Teacher requireTeacher(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Teacher", id));
    }

    private void applyRequest(Teacher t, TeacherRequest r) {
        t.setFirstName(r.firstName());
        t.setLastName(r.lastName());
        t.setEmail(r.email());
        t.setDateOfBirth(r.dateOfBirth());
        t.setPosition(r.position());
    }
}
