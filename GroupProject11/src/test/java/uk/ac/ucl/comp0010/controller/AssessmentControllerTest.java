package uk.ac.ucl.comp0010.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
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
import java.util.HashMap;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ucl.comp0010.dto.AssessmentDto;
import uk.ac.ucl.comp0010.exception.ExceptionHandlerAdvice;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.service.AssessmentService;
import uk.ac.ucl.comp0010.service.ModuleService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AssessmentControllerTest {

  private MockMvc mockMvc;

  @Mock
  private AssessmentService assessmentService;

  @Mock
  private ModuleService moduleService;

  @InjectMocks
  private AssessmentController assessmentController;

  private AssessmentDto assessmentDto;
  private Assessment assessment;

  public static String asJsonString(final Object obj) {
    try {
      return new ObjectMapper().writeValueAsString(obj);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @BeforeEach
  public void setUp() {
    MockitoAnnotations.openMocks(this);
    assessment = new Assessment();
    assessment.setWeight(10.0);
    assessment.setFeedback("Good work");
    assessmentDto = new AssessmentDto(assessment);
    assessmentController = new AssessmentController(assessmentService, moduleService);
    mockMvc = standaloneSetup(assessmentController)
        .setControllerAdvice(new ExceptionHandlerAdvice())
        .build();

    when(moduleService.findByCode(anyString())).thenReturn(new Module());

  }

  @Test
  public void testCreateAssessment() throws Exception {
    when(assessmentService.createAssessment(anyLong(), any(Assessment.class))).thenReturn(
        assessment);
    mockMvc.perform(post("/assessment/add?professorId=1").contentType(MediaType.APPLICATION_JSON)
            .content(asJsonString(assessmentDto))
            .contentType("application/json"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testCreateAssessmentInvalidData() throws Exception {
    when(assessmentService.createAssessment(anyLong(), any(Assessment.class)))
        .thenThrow(new IllegalArgumentException(null));
    mockMvc.perform(post("/assessment/add?professorId=1").contentType(MediaType.APPLICATION_JSON)
            .content(asJsonString(assessmentDto)))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testCreateAssessmentUnauthorised() throws Exception {
    when(assessmentService.createAssessment(anyLong(), any(Assessment.class)))
        .thenThrow(new UnauthorisedAccessException("Only professors can perform this action"));
    mockMvc.perform(post("/assessment/add?professorId=1").contentType(MediaType.APPLICATION_JSON)
            .content(asJsonString(assessmentDto)))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteAssessment() throws Exception {
    doNothing().when(assessmentService).deleteAssessment(1L, 1L);
    mockMvc.perform(delete("/assessment/delete?professorId=1&assessmentId=1"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteAssessmentInvalidData() throws Exception {
    doThrow(new IllegalArgumentException(null)).when(assessmentService).deleteAssessment(1L, 1L);
    mockMvc.perform(delete("/assessment/delete?professorId=1&assessmentId=1"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteAssessmentUnauthorised() throws Exception {
    doThrow(new UnauthorisedAccessException("Only professors can perform this action"))
        .when(assessmentService).deleteAssessment(1L, 1L);
    mockMvc.perform(delete("/assessment/delete?professorId=1&assessmentId=1"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateAssessment() throws Exception {
    when(
        assessmentService.updateAssessment(anyLong(), anyLong(), any(Assessment.class))).thenReturn(
        assessment);
    mockMvc.perform(put("/assessment/update?professorId=1&assessmentId=1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(asJsonString(assessmentDto)))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateAssessmentInvalidData() throws Exception {
    when(assessmentService.updateAssessment(anyLong(), anyLong(), any(Assessment.class)))
        .thenThrow(new IllegalArgumentException(null));
    mockMvc.perform(put("/assessment/update?professorId=1&assessmentId=1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(asJsonString(assessmentDto)))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateAssessmentUnauthorised() throws Exception {
    when(assessmentService.updateAssessment(anyLong(), anyLong(), any(Assessment.class)))
        .thenThrow(new UnauthorisedAccessException("Only professors can perform this action"));
    mockMvc.perform(put("/assessment/update?professorId=1&assessmentId=1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(asJsonString(assessmentDto)))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testGetAssessmentsForModule() throws Exception {
    Module module = new Module();
    when(assessmentService.getAssessmentsForModule(anyLong(), any(Module.class)))
        .thenReturn(List.of(new Assessment()));
    mockMvc.perform(get("/assessment?professorId=1&moduleCode=1"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testGetAssessmentsForModuleInvalidData() throws Exception {
    Module module = new Module();
    when(assessmentService.getAssessmentsForModule(anyLong(), any(Module.class)))
        .thenThrow(new IllegalArgumentException(null));
    mockMvc.perform(get("/assessment?professorId=1&moduleCode=1"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testGetAssessmentsForModuleUnauthorised() throws Exception {
    Module module = new Module();
    when(assessmentService.getAssessmentsForModule(anyLong(), any(Module.class)))
        .thenThrow(new UnauthorisedAccessException("Only professors can perform this action"));
    mockMvc.perform(get("/assessment?professorId=1&moduleCode=1"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

@Test
  public void testGetAssessmentStats() throws Exception {
    HashMap<String, Double> stats = new HashMap<>();
    when(assessmentService.getAssessmentStatistics(1L, 1L)).thenReturn(stats);
    mockMvc.perform(get("/assessment/stats?assessmentId=1&professorId=1"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testGetAssessmentStatsInvalidData() throws Exception {
    when(assessmentService.getAssessmentStatistics(1L, 1L)).thenThrow(
        new IllegalArgumentException(null));
    mockMvc.perform(get("/assessment/stats?assessmentId=1&professorId=1"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testGetAssessmentStatsUnauthorised() throws Exception {
    when(assessmentService.getAssessmentStatistics(1L, 1L)).thenThrow(new UnauthorisedAccessException("Only professors can perform this action"));
    mockMvc.perform(get("/assessment/stats?assessmentId=1&professorId=1"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }
}
