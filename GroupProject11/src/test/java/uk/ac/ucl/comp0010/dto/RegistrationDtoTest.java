package uk.ac.ucl.comp0010.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import uk.ac.ucl.comp0010.model.Account;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;

public class RegistrationDtoTest {

  @Test
  void testGettersAndSetters() {
    RegistrationDto registrationDto = new RegistrationDto();
    registrationDto.setId(1L);
    registrationDto.setStudentId(2L);
    registrationDto.setModuleCode("CS101");

    assertEquals(1L, registrationDto.getId());
    assertEquals(2L, registrationDto.getStudentId());
    assertEquals("CS101", registrationDto.getModuleCode());
  }

  @Test
  void testConstructor() {
    Registration registration = new Registration();
    registration.setId(1L);
    Account student = new Account();
    student.setId(2L);
    registration.setStudent(student);
    Module module = new Module();
    module.setCode("CS101");
    registration.setModule(module);

    RegistrationDto registrationDto = new RegistrationDto(registration);

    assertEquals(1L, registrationDto.getId());
    assertEquals(2L, registrationDto.getStudentId());
    assertEquals("CS101", registrationDto.getModuleCode());
  }
}