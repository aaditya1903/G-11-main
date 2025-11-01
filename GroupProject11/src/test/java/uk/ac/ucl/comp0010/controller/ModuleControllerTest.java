package uk.ac.ucl.comp0010.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ucl.comp0010.dto.ModuleDto;
import uk.ac.ucl.comp0010.exception.ExceptionHandlerAdvice;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.service.CourseService;
import uk.ac.ucl.comp0010.service.ModuleService;
import uk.ac.ucl.comp0010.service.ModuleService.Statistics;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ModuleControllerTest {

  private MockMvc mockMvc;

  @Mock
  private ModuleService moduleService;

  @Mock
  private CourseService courseService;

  @InjectMocks
  private ModuleController moduleController;

  private ModuleDto moduleDto;
  private Module module;
  private Course course;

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
    moduleController = new ModuleController(moduleService, courseService);
    module = new Module();
    module.setCode("CS101");
    module.setName("Computer Science 101");
    module.setMnc(false);
    Account moduleLead = new Account();
    moduleLead.setId(3L);
    moduleLead.setFirstName("Deep");
    moduleLead.setLastName("Datta");
    module.setModuleLead(moduleLead);
    course = new Course();
    course.setCourseName("Computer Science");
    module.setCourseName(course);
    Assessment assessment = new Assessment();
    assessment.setWeight(100.0);
    assessment.setModule(module);
    module.setAssessments(List.of(assessment));
    moduleDto = new ModuleDto(module);

    mockMvc = standaloneSetup(moduleController)
        .setControllerAdvice(new ExceptionHandlerAdvice())
        .build();
  }

  @Test
  public void testGetAllModules() throws Exception {
    when(moduleService.getAllModules(1L)).thenReturn(List.of(new Module()));
    mockMvc.perform(get("/module?adminId=1")).andExpect(result -> assertEquals(200,
        result.getResponse().getStatus()));
  }

  @Test
  public void testGetAllModulesInvalidData() throws Exception {
    when(moduleService.getAllModules(1L)).thenThrow(new IllegalArgumentException(null));
    mockMvc.perform(get("/module?adminId=1")).andExpect(result -> assertEquals(400,
        result.getResponse().getStatus()));
  }

  @Test
  public void testGetAllModulesUnauthorised() throws Exception {
    when(moduleService.getAllModules(1L))
        .thenThrow(new UnauthorisedAccessException("Only admins can access this."));
    mockMvc.perform(get("/module?adminId=1")).andExpect(result -> assertEquals(403,
        result.getResponse().getStatus()));
  }

  @Test
  public void testGetEnrolledModules() throws Exception {
    when(moduleService.getEnrolledModules(1L)).thenReturn(List.of(new Module()));
    mockMvc.perform(get("/module/student?studentId=1")).andExpect(result -> assertEquals(200,
        result.getResponse().getStatus()));
  }

  @Test
  public void testGetEnrolledModulesInvalidData() throws Exception {
    when(moduleService.getEnrolledModules(1L)).thenThrow(new IllegalArgumentException(null));
    mockMvc.perform(get("/module/student?studentId=1")).andExpect(result -> assertEquals(400,
        result.getResponse().getStatus()));
  }

  @Test
  public void testGetEnrolledModulesUnauthorised() throws Exception {
    when(moduleService.getEnrolledModules(1L))
        .thenThrow(new UnauthorisedAccessException("Only students can view enrolled modules."));
    mockMvc.perform(get("/module/student?studentId=1")).andExpect(result -> assertEquals(403,
        result.getResponse().getStatus()));
  }

  @Test
  public void testCreateModule() throws Exception {
    Module module = new Module();
    when(courseService.getAllCourses(anyLong())).thenReturn(List.of(course));
    when(moduleService.createModule(anyLong(), any(Module.class))).thenReturn(module);
    mockMvc.perform(post("/module/add?adminId=1").contentType("application/json")
            .content(asJsonString(moduleDto)))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testCreateModuleInvalidData() throws Exception {
    Module module = new Module();
    when(courseService.getAllCourses(anyLong())).thenReturn(List.of(course));
    when(moduleService.createModule(anyLong(), any(Module.class))).thenThrow(
        new IllegalArgumentException(null));
    mockMvc.perform(post("/module/add?adminId=1").contentType("application/json")
            .content(asJsonString(moduleDto)))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testCreateModuleUnauthorised() throws Exception {
    Module module = new Module();
    when(courseService.getAllCourses(anyLong())).thenReturn(List.of(course));
    when(moduleService.createModule(anyLong(), any(Module.class)))
        .thenThrow(new UnauthorisedAccessException("Only admins can create modules."));
    mockMvc.perform(post("/module/add?adminId=1").contentType("application/json")
            .content(asJsonString(moduleDto)))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateModule() throws Exception {
    Module updatedModule = new Module();
    updatedModule.setCode("CS101");
    updatedModule.setName("Computer Science 101");
    updatedModule.setMnc(false);
    when(courseService.getAllCourses(anyLong())).thenReturn(List.of(course));
    when(moduleService.updateModule(anyLong(), anyString(), any(Module.class),
        anyLong(), anyString())).thenReturn(updatedModule);
    mockMvc.perform(put("/module/update?adminId=1").contentType("application/json")
            .content(asJsonString(moduleDto)))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateModuleInvalidData() throws Exception {
    when(moduleService.updateModule(anyLong(), anyString(), any(Module.class), anyLong(),
        anyString()))
        .thenThrow(new IllegalArgumentException(null));
    when(courseService.getAllCourses(anyLong())).thenReturn(List.of(course));
    mockMvc.perform(put("/module/update?adminId=1").contentType("application/json")
            .content(asJsonString(moduleDto)))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateModuleUnauthorised() throws Exception {
    when(courseService.getAllCourses(anyLong())).thenReturn(List.of(course));
    when(moduleService.updateModule(anyLong(), anyString(), any(Module.class), anyLong(),
        anyString()))
        .thenThrow(new UnauthorisedAccessException("Only admins can update modules."));
    mockMvc.perform(put("/module/update?adminId=1").contentType("application/json")
            .content(asJsonString(moduleDto)))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteModule() throws Exception {
    doNothing().when(moduleService).deleteModule(1L, "CS101");
    mockMvc.perform(delete("/module/delete?adminId=1&moduleCode=CS101"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteModuleInvalidData() throws Exception {
    doThrow(new IllegalArgumentException(null)).when(moduleService).deleteModule(1L, "CS101");
    mockMvc.perform(delete("/module/delete?adminId=1&moduleCode=CS101"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteModuleUnauthorised() throws Exception {
    doThrow(new UnauthorisedAccessException("Only admins can delete modules.")).when(moduleService)
        .deleteModule(1L, "CS101");
    mockMvc.perform(delete("/module/delete?adminId=1&moduleCode=CS101"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testGetModulesForProfessor() throws Exception {
    when(moduleService.getModulesForProfessor(1L)).thenReturn(List.of(new Module()));
    mockMvc.perform(get("/module/professor?professorId=1")).andExpect(result -> assertEquals(200,
        result.getResponse().getStatus()));
  }

  @Test
  public void testGetModulesForProfessorInvalidData() throws Exception {
    when(moduleService.getModulesForProfessor(1L)).thenThrow(new IllegalArgumentException(null));
    mockMvc.perform(get("/module/professor?professorId=1")).andExpect(result -> assertEquals(400,
        result.getResponse().getStatus()));
  }

  @Test
  public void testGetModulesForProfessorUnauthorised() throws Exception {
    when(moduleService.getModulesForProfessor(1L))
        .thenThrow(new UnauthorisedAccessException("Only professors can view their modules."));
    mockMvc.perform(get("/module/professor?professorId=1")).andExpect(result -> assertEquals(403,
        result.getResponse().getStatus()));
  }

  @Test
  public void testGetModuleStatistics() throws Exception {
    Statistics stats = new Statistics(85.0, 60.0, 95.0);
    when(moduleService.getModuleStatistics(1L, "CS101")).thenReturn(stats);
    mockMvc.perform(get("/module/stats?professorId=1&moduleCode=CS101"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testGetModuleStatisticsInvalidData() throws Exception {
    when(moduleService.getModuleStatistics(1L, "CS101")).thenThrow(
        new IllegalArgumentException(null));
    mockMvc.perform(get("/module/stats?professorId=1&moduleCode=CS101"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testGetModuleStatisticsUnauthorised() throws Exception {
    when(moduleService.getModuleStatistics(1L, "CS101"))
        .thenThrow(new UnauthorisedAccessException("Only professors can view statistics."));
    mockMvc.perform(get("/module/stats?professorId=1&moduleCode=CS101"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testGetStudentMark() throws Exception {
    when(moduleService.getStudentMark("COMP0010", 1L)).thenReturn(85.0);
    mockMvc.perform(get("/module/mark?moduleCode=COMP0010&studentId=1"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testGetStudentMarkInvalidData() throws Exception {
    when(moduleService.getStudentMark("COMP0010", 1L)).thenThrow(
        new IllegalArgumentException(null));
    mockMvc.perform(get("/module/mark?moduleCode=COMP0010&studentId=1"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testGetStudentMarkUnauthorised() throws Exception {
    when(moduleService.getStudentMark("COMP0010", 1L))
        .thenThrow(new UnauthorisedAccessException("Only students can access this."));
    mockMvc.perform(get("/module/mark?moduleCode=COMP0010&studentId=1"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testCreateCourseNotFound() throws Exception {
    Course course = new Course();
    course.setCourseName("Computer Science");
    moduleDto.setCourseName("Not computer science");
    when(courseService.getAllCourses(anyLong())).thenReturn(List.of(course));
    mockMvc.perform(post("/module/add?adminId=1").contentType("application/json")
            .content(asJsonString(moduleDto)))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testCreateModuleNoLead() throws Exception {
    Module module = new Module();
    moduleDto.setModuleLeadId(null);
    when(courseService.getAllCourses(anyLong())).thenReturn(List.of(course));
    when(moduleService.createModule(anyLong(), any(Module.class))).thenReturn(module);
    mockMvc.perform(post("/module/add?adminId=1").contentType("application/json")
            .content(asJsonString(moduleDto)))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }
}
