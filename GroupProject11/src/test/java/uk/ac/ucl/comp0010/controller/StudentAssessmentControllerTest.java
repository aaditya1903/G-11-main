package uk.ac.ucl.comp0010.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ucl.comp0010.dto.StudentAssessmentDto;
import uk.ac.ucl.comp0010.exception.ExceptionHandlerAdvice;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.StudentAssessment;
import uk.ac.ucl.comp0010.service.StudentAssessmentService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class StudentAssessmentControllerTest {

  private MockMvc mockMvc;

  @Mock
  StudentAssessmentService studentAssessmentService;

  @InjectMocks
  StudentAssessmentController studentAssessmentController;

  private StudentAssessmentDto studentAssessmentDto;
  private StudentAssessment studentAssessment;
  private Assessment assessment;
  private Registration registration;

  public static String asJsonString(final Object obj) {
    try {
      return new ObjectMapper().writeValueAsString(obj);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @BeforeEach
  public void setUp() {
    studentAssessment = new StudentAssessment();
    assessment = new Assessment();
    assessment.setId(0L);
    registration = new Registration();
    registration.setId(0L);
    registration.setStudent(new Account());
    studentAssessment.setAssessment(assessment);
    studentAssessment.setRegistration(registration);
    studentAssessment.setScore(100F);
    studentAssessment.setIndividualFeedback("Good job!");
    studentAssessment.setId(0L);
    studentAssessmentDto = new StudentAssessmentDto(studentAssessment);
    MockitoAnnotations.openMocks(this);
    studentAssessmentController = new StudentAssessmentController(studentAssessmentService);
    mockMvc = standaloneSetup(studentAssessmentController)
        .setControllerAdvice(new ExceptionHandlerAdvice())
        .build();
  }

  @Test
  public void testAdd() throws Exception {
    when(studentAssessmentService.createStudentAssessment(studentAssessment, 0L)).thenReturn(0L);
    // Test addRegistration method
    mockMvc.perform(post("/student-assessment/add?professorId=0")
            .contentType("application/json")
            .content(asJsonString(studentAssessmentDto)))
        .andExpect(result -> assertEquals("0", result.getResponse().getContentAsString()));
  }

  @Test
  public void testAddInvalidData() throws Exception {
    when(studentAssessmentService.createStudentAssessment(any(StudentAssessment.class),
        anyLong())).thenThrow(
        new IllegalArgumentException(null));
    // Test addRegistration method with invalid data
    mockMvc.perform(post("/student-assessment/add?professorId=0")
            .contentType("application/json")
            .content(asJsonString(studentAssessmentDto)))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testAddUnauthorised() throws Exception {
    when(studentAssessmentService.createStudentAssessment(any(StudentAssessment.class),
        anyLong())).thenThrow(
        new UnauthorisedAccessException("Only professors can perform this operation."));
    // Test addRegistration method with unauthorised access
    mockMvc.perform(post("/student-assessment/add?professorId=0")
            .contentType("application/json")
            .content(asJsonString(studentAssessmentDto)))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdate() throws Exception {
    when(studentAssessmentService.updateStudentAssessment(any(StudentAssessment.class),
        anyLong())).thenReturn(
        studentAssessment);
    // Test updateRegistration method
    mockMvc.perform(put("/student-assessment/update?professorId=0")
            .contentType("application/json")
            .content(asJsonString(studentAssessmentDto)))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateInvalidData() throws Exception {
    when(studentAssessmentService.updateStudentAssessment(any(StudentAssessment.class),
        anyLong())).thenThrow(new IllegalArgumentException(null));
    // Test updateRegistration method with invalid data
    mockMvc.perform(put("/student-assessment/update?professorId=0")
            .contentType("application/json")
            .content(asJsonString(studentAssessmentDto)))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateUnauthorised() throws Exception {
    when(studentAssessmentService.updateStudentAssessment(any(StudentAssessment.class),
        anyLong())).thenThrow(
        new UnauthorisedAccessException("Only professors can perform this operation."));
    // Test updateRegistration method with unauthorised access
    mockMvc.perform(put("/student-assessment/update?professorId=0")
            .contentType("application/json")
            .content(asJsonString(studentAssessmentDto)))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testDelete() throws Exception {
    doNothing().when(studentAssessmentService).deleteStudentAssessment(0L, 0L);
    // Test deleteRegistration method
    mockMvc.perform(delete("/student-assessment/delete?studentAssessmentId=0&professorId=0"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteInvalidData() throws Exception {
    doThrow(new IllegalArgumentException(null)).when(studentAssessmentService)
        .deleteStudentAssessment(0L, 0L);
    // Test deleteRegistration method with invalid data
    mockMvc.perform(delete("/student-assessment/delete?studentAssessmentId=0&professorId=0"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteUnauthorised() throws Exception {
    doThrow(new UnauthorisedAccessException("")).when(studentAssessmentService)
        .deleteStudentAssessment(0L, 0L);
    // Test deleteRegistration method with unauthorised access
    mockMvc.perform(delete("/student-assessment/delete?studentAssessmentId=0&professorId=0"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testGetModule() throws Exception {
    when(studentAssessmentService.getStudentAssessmentsForModule("COMP0010", 0L))
        .thenReturn(Collections.singletonList(studentAssessment));
    // Test getModule method
    mockMvc.perform(get("/student-assessment/module?moduleCode=COMP0010&professorId=0"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testGetModuleInvalidData() throws Exception {
    when(studentAssessmentService.getStudentAssessmentsForModule("COMP0010", 0L)).thenThrow(
        new IllegalArgumentException(null));
    // Test getModule method with invalid data
    mockMvc.perform(get("/student-assessment/module?moduleCode=COMP0010&professorId=0"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testGetModuleUnauthorised() throws Exception {
    when(studentAssessmentService.getStudentAssessmentsForModule("COMP0010", 0L)).thenThrow(
        new UnauthorisedAccessException("Only professors can perform this operation."));
    // Test getModule method with unauthorised access
    mockMvc.perform(get("/student-assessment/module?moduleCode=COMP0010&professorId=0"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testGetStudent() throws Exception {
    when(studentAssessmentService.getStudentAssessmentsForStudent(0L))
        .thenReturn(Collections.singletonList(studentAssessment));
    // Test getStudent method
    mockMvc.perform(get("/student-assessment/student?studentId=0"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testGetStudentInvalidData() throws Exception {
    when(studentAssessmentService.getStudentAssessmentsForStudent(0L)).thenThrow(
        new IllegalArgumentException(null));
    // Test getStudent method with invalid data
    mockMvc.perform(get("/student-assessment/student?studentId=0"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testGetStudentUnauthorised() throws Exception {
    when(studentAssessmentService.getStudentAssessmentsForStudent(0L)).thenThrow(
        new UnauthorisedAccessException("Only students can perform this operation."));
    // Test getStudent method with unauthorised access
    mockMvc.perform(get("/student-assessment/student?studentId=0"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }
}
