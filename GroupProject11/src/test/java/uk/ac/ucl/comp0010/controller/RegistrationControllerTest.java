package uk.ac.ucl.comp0010.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.exception.ExceptionHandlerAdvice;
import uk.ac.ucl.comp0010.exception.IllegalArgumentException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.service.RegistrationService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class RegistrationControllerTest {

  private MockMvc mockMvc;

  @Mock
  private RegistrationService registrationService;

  @InjectMocks
  private RegistrationController registrationController;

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
    registrationController = new RegistrationController(registrationService);
    mockMvc = standaloneSetup(registrationController)
        .setControllerAdvice(new ExceptionHandlerAdvice())
        .build();
  }

  @Test
  public void testAdd() throws Exception {
    when(registrationService.registerStudentToModule(1L, "COMP0010", 2L)).thenReturn(1L);
    // Test addRegistration method
    mockMvc.perform(post("/registration/add?studentId=1&moduleCode=COMP0010&adminId=2"))
        .andExpect(result -> assertEquals("1", result.getResponse().getContentAsString()));
  }

  @Test
  public void testAddInvalidData() throws Exception {
    when(registrationService.registerStudentToModule(1L, "COMP0010", 2L)).thenThrow(
        new IllegalArgumentException(null));
    // Test addRegistration method with invalid data
    mockMvc.perform(post("/registration/add?studentId=1&moduleCode=COMP0010&adminId=2"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testAddUnauthorised() throws Exception {
    when(registrationService.registerStudentToModule(1L, "COMP0010", 2L)).thenThrow(
        new UnauthorisedAccessException("Only admins can perform this operation."));
    // Test addRegistration method with unauthorised access
    mockMvc.perform(post("/registration/add?studentId=1&moduleCode=COMP0010&adminId=2"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testDelete() throws Exception {
    doNothing().when(registrationService).deleteRegistration(1L, 2L);
    // Test deleteRegistration method
    mockMvc.perform(delete("/registration/delete?registrationId=1&adminId=2"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteInvalidData() throws Exception {
    doThrow(new IllegalArgumentException(null)).when(registrationService)
        .deleteRegistration(1L, 2L);
    // Test deleteRegistration method with invalid data
    mockMvc.perform(delete("/registration/delete?registrationId=1&adminId=2"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteUnauthorised() throws Exception {
    doThrow(new UnauthorisedAccessException("Only admins can perform this operation."))
        .when(registrationService).deleteRegistration(1L, 2L);
    // Test deleteRegistration method with unauthorised access
    mockMvc.perform(delete("/registration/delete?registrationId=1&adminId=2"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testGetModule() throws Exception {
    Account account = new Account();
    account.setAccountType(AccountType.STUDENT);

    when(registrationService.getStudentsForModule(anyString(), anyLong()))
        .thenReturn(List.of(account));
    // Test getModule method
    mockMvc.perform(get("/registration/module?moduleCode=COMP0010&accountId=2"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testGetModuleInvalidData() throws Exception {
    when(registrationService.getStudentsForModule("COMP0010", 2L)).thenThrow(
        new IllegalArgumentException(null));
    // Test getModule method with invalid data
    mockMvc.perform(get("/registration/module?moduleCode=COMP0010&accountId=2"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testGetModuleUnauthorised() throws Exception {
    when(registrationService.getStudentsForModule("COMP0010", 2L)).thenThrow(
        new UnauthorisedAccessException("Only admins can perform this operation."));
    // Test getModule method with unauthorised access
    mockMvc.perform(get("/registration/module?moduleCode=COMP0010&accountId=2"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testGetStudent() throws Exception {
    when(registrationService.getRegistrationsForStudent(1L, 2L))
        .thenReturn(List.of(new Registration()));
    // Test getStudent method
    mockMvc.perform(get("/registration/student?studentId=1&adminId=2"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testGetStudentInvalidData() throws Exception {
    when(registrationService.getRegistrationsForStudent(1L, 2L)).thenThrow(
        new IllegalArgumentException(null));
    // Test getStudent method with invalid data
    mockMvc.perform(get("/registration/student?studentId=1&adminId=2"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testGetStudentUnauthorised() throws Exception {
    when(registrationService.getRegistrationsForStudent(1L, 2L)).thenThrow(
        new UnauthorisedAccessException("Only admins can perform this operation."));
    // Test getStudent method with unauthorised access
    mockMvc.perform(get("/registration/student?studentId=1&adminId=2"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }
}
