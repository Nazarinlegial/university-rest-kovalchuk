package ua.university.sms.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ua.university.sms.repository.StudentRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Інтеграційні тести StudentController: повний стек Spring + H2. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentControllerIT {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanUp() {
        studentRepository.deleteAll();
    }

    @Test
    void createStudent_returns201AndBody() throws Exception {
        mvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Іван","lastName":"Петренко","email":"ivan@example.com",
                                 "enrollmentYear":2024,"status":"ACTIVE"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Іван"))
                .andExpect(jsonPath("$.email").value("ivan@example.com"));
    }

    @Test
    void createInvalidStudent_returns400() throws Exception {
        mvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"","lastName":"","email":"not-an-email",
                                 "enrollmentYear":2024,"status":"ACTIVE"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getMissingStudent_returns404() throws Exception {
        mvc.perform(get("/api/students/777"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listStudents_returns200() throws Exception {
        mvc.perform(get("/api/students"))
                .andExpect(status().isOk());
    }

    @Test
    void filterByStatus_works() throws Exception {
        createStudent("a@x.com");
        mvc.perform(get("/api/students").param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    private void createStudent(String email) throws Exception {
        mvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"Anna\",\"lastName\":\"Brown\",\"email\":\"" + email
                        + "\",\"enrollmentYear\":2024,\"status\":\"ACTIVE\"}"));
    }
}
