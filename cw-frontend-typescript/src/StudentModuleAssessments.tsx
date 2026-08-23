import { useEffect, useState } from "react";
import axios from "axios";
import { useParams } from "react-router-dom";
import { API_ENDPOINT } from "./config";
import { List, ListItem, ListItemText, Alert, Divider } from "@mui/material";
import { showError } from "./Error";

interface Module {
  code: string;
  name: string;
  moduleNonCondonable: boolean;
  courseName: string;
  moduleLeadId: number;
  assessments: Assessment[];
}

interface Assessment {
  id: number;
  name: string;
  weight: number;
  feedback: string;
  moduleCode: string;
}

interface StudentAssessment {
  id: number;
  score: number;
  individualFeedback: string;
  registrationId: number;
  assessmentId: number;
  studentId: number;
}

const StudentModuleAssessments = () => {
  const { moduleCode } = useParams<{ moduleCode: string }>();
  const studentId = sessionStorage.getItem("studentId");
  const [module, setModule] = useState<Module | null>(null);
  const [studentAssessments, setStudentAssessments] = useState<StudentAssessment[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchModule = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/module/student`, {
          params: { studentId },
        });
        const modules: Module[] = response.data;
        const specificModule = modules.find((mod) => mod.code === moduleCode);
        setModule(specificModule || null);
      } catch (error: unknown) {
        showError(error, setError, "Error fetching enrolled modules.");
        console.error("Error fetching module:", error);
      }
    };

    const fetchStudentAssessments = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/student-assessment/student`, {
          params: { studentId },
        });
        const allAssessments: StudentAssessment[] = response.data;

        // Group assessments by `assessmentId` and find the best score for each
        const bestAssessments = Object.values(
            allAssessments.reduce((acc, assessment) => {
              const existing = acc[assessment.assessmentId];
              if (!existing || assessment.score > existing.score) {
                acc[assessment.assessmentId] = assessment;
              }
              return acc;
            }, {} as Record<number, StudentAssessment>)
        );

        setStudentAssessments(bestAssessments);
      } catch (error: unknown) {
        showError(error, setError, "Error fetching student assessments.");
        console.error("Error fetching student assessments:", error);
      }
    };

    fetchModule();
    fetchStudentAssessments();
  }, [studentId, moduleCode]);

  return (
      <div>
        <h2>Module Assessments</h2>
        {error && <Alert severity="error">{error}</Alert>}
        {module ? (
            <div>
              <ListItem>
                <ListItemText
                    primary={`Module: ${module.name} (Code: ${module.code})`}
                    secondary={`Course: ${module.courseName} | Module Lead ID: ${module.moduleLeadId} | Non-Condonable: ${
                        module.moduleNonCondonable ? "Yes" : "No"
                    }`}
                />
              </ListItem>
              <Divider />
              <h4>Assessments:</h4>
              <List>
                {module.assessments && module.assessments.length > 0 ? (
                    module.assessments.map((assessment) => {
                      const studentAssessment = studentAssessments.find(
                          (sa) => sa.assessmentId === assessment.id
                      );
                      return (
                          <ListItem key={assessment.id}>
                            <ListItemText
                                primary={`${assessment.name}`}
                                secondary={
                                  <>
                                    {studentAssessment ? (
                                        <>
                                          <div>Score: {studentAssessment.score}</div>
                                          <div>Weight: {assessment.weight}</div>
                                          <div>Individual Feedback: {studentAssessment.individualFeedback}</div>
                                        </>
                                    ) : (
                                        <div>No submissions yet for this assessment.</div>
                                    )}
                                    <div>Class Feedback: {assessment.feedback}</div>
                                  </>
                                }
                            />
                          </ListItem>
                      );
                    })
                ) : (
                    <ListItem>
                      <ListItemText primary="No assessments available for this module." />
                    </ListItem>
                )}
              </List>
            </div>
        ) : (
            !error && <p>No module found with the provided code.</p>
        )}
      </div>
  );
};

export default StudentModuleAssessments;
