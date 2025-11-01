package uk.ac.ucl.comp0010.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import uk.ac.ucl.comp0010.model.Assessment;
import uk.ac.ucl.comp0010.model.Module;

@DataJpaTest
public class AssessmentRepositoryTest {

  @Autowired
  private AssessmentRepository assessmentRepository;

  @Autowired
  private ModuleRepository moduleRepository;

  @AfterEach
  void tearDown() {
    assessmentRepository.deleteAll();
  }

  @Test
  public void testSaveAssessment() {
    Assessment assessment = new Assessment();
    assessment.setName("Test Assessment");
    assessmentRepository.save(assessment);

    assertNotNull(assessmentRepository.findById(1L));
  }

  @Test
  public void testDeleteAssessment() {
    Assessment assessment = new Assessment();
    assessment.setName("Test Assessment");
    assessmentRepository.save(assessment);
    Long assessmentId = assessment.getId();
    assessmentRepository.deleteById(assessmentId);

    assertFalse(assessmentRepository.findById(assessment.getId()).isPresent());
  }

  @Test
  public void testSaveFeedback() {
    Assessment assessment = new Assessment();
    assessment.setFeedback("Good job!");
    assessment.setName("Test Assessment");

    assessmentRepository.save(assessment);

    String feedback = assessmentRepository.findById(assessment.getId()).get().getFeedback();
    assertEquals("Good job!", feedback);
  }

  @Test
  public void testGetAllAssessmentsForModule() {
    Module module = new Module();
    module.setCode("COMP0010");
    moduleRepository.save(module);

    Module module2 = new Module();
    module2.setCode("COMP0011");
    moduleRepository.save(module2);

    Assessment assessment1 = new Assessment();
    assessment1.setName("Test Assessment");
    assessment1.setModule(module);
    assessment1.setFeedback("Good job!");
    assessmentRepository.save(assessment1);

    Assessment assessment2 = new Assessment();
    assessment2.setName("Test Assessment");
    assessment2.setModule(module);
    assessment2.setFeedback("Great work!");
    assessmentRepository.save(assessment2);

    Assessment assessment3 = new Assessment();
    assessment3.setName("Test Assessment");
    assessment3.setModule(module2);
    assessment3.setFeedback("Terrible!");
    assessmentRepository.save(assessment3);

    List<Assessment> assessmentList = assessmentRepository.findByModule(module);
    assertEquals(2, assessmentList.size());
    assertEquals("Good job!", assessmentList.get(0).getFeedback());
    assertEquals("Great work!", assessmentList.get(1).getFeedback());
  }
}
