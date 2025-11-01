package uk.ac.ucl.comp0010.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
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

import uk.ac.ucl.comp0010.dto.CourseDto;
import uk.ac.ucl.comp0010.exception.ExceptionHandlerAdvice;
import uk.ac.ucl.comp0010.exception.InvalidDataException;
import uk.ac.ucl.comp0010.exception.UnauthorisedAccessException;
import uk.ac.ucl.comp0010.model.Course;
import uk.ac.ucl.comp0010.service.CourseService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CourseControllerTest {

  private MockMvc mockMvc;

  @Mock
  private CourseService courseService;

  @InjectMocks
  private CourseController courseController;

  private CourseDto courseDto;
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
    course = new Course();
    course.setCourseName("Test Course");
    courseDto = new CourseDto(course);
    MockitoAnnotations.openMocks(this);
    courseController = new CourseController(courseService);
    mockMvc = standaloneSetup(courseController)
        .setControllerAdvice(new ExceptionHandlerAdvice())
        .build();
  }

  @Test
  public void testAddCourse() throws Exception {
    when(courseService.createCourse(any(Course.class), anyLong())).thenReturn(course);

    mockMvc.perform(post("/course/add?adminId=1")
            .contentType("application/json")
            .content(asJsonString(courseDto)))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testAddCourseInvalidData() throws Exception {
    when(courseService.createCourse(any(Course.class), anyLong())).thenThrow(new InvalidDataException("Invalid data"));

    mockMvc.perform(post("/course/add?adminId=1")
            .contentType("application/json")
            .content(asJsonString(courseDto)))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testAddCourseUnauthorised() throws Exception {
    when(courseService.createCourse(any(Course.class), anyLong())).thenThrow(new UnauthorisedAccessException("Only admins can add courses."));

    mockMvc.perform(post("/course/add?adminId=1")
            .contentType("application/json")
            .content(asJsonString(courseDto)))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testUpdateCourse() throws Exception {
    when(courseService.createCourse(any(Course.class), anyLong())).thenReturn(course);

    mockMvc.perform(put("/course/update?adminId=1")
            .contentType("application/json")
            .content(asJsonString(courseDto)))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteCourse() throws Exception {
    doNothing().when(courseService).deleteCourse(any(Course.class), anyLong());

    mockMvc.perform(delete("/course/delete?courseName=Test Course&adminId=1"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteCourseInvalidData() throws Exception {
    doThrow(new InvalidDataException("Course not found")).when(courseService).deleteCourse(any(Course.class), anyLong());

    mockMvc.perform(delete("/course/delete?courseName=Test Course&adminId=1"))
        .andExpect(result -> assertEquals(400, result.getResponse().getStatus()));
  }

  @Test
  public void testDeleteCourseUnauthorised() throws Exception {
    doThrow(new UnauthorisedAccessException("Only admins can delete courses")).when(courseService).deleteCourse(any(Course.class), anyLong());

    mockMvc.perform(delete("/course/delete?courseName=Test Course&adminId=1"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }

  @Test
  public void testGetAllCourses() throws Exception {
    when(courseService.getAllCourses(anyLong())).thenReturn(Collections.singletonList(course));

    mockMvc.perform(get("/course/all?adminId=1"))
        .andExpect(result -> assertEquals(200, result.getResponse().getStatus()));
  }

  @Test
  public void testGetAllCoursesUnauthorised() throws Exception {
    when(courseService.getAllCourses(anyLong())).thenThrow(new UnauthorisedAccessException("Only admins can view courses."));

    mockMvc.perform(get("/course/all?adminId=1"))
        .andExpect(result -> assertEquals(403, result.getResponse().getStatus()));
  }
}
