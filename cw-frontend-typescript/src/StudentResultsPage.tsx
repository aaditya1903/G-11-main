import React, { useEffect, useState } from "react";
import axios from "axios";
import { useParams, useLocation } from "react-router-dom";
import { API_ENDPOINT } from "./config";
import { List, ListItem, ListItemText, Alert } from "@mui/material";
import { showError } from "./Error";

interface Assessment {
  id: number;
  name: string;
  maxScore: number;
}

interface StudentAssessment {
  assessmentId: number;
  studentId: number;
  score: number;
}

const StudentResultsPage = () => {
  const { moduleCode, studentId } = useParams<{ moduleCode: string; studentId: string }>();
  const location = useLocation();
  const queryParams = new URLSearchParams(location.search);
  const professorId = queryParams.get("professorId");
  const [assessments, setAssessments] = useState<Assessment[]>([]);
  const [studentAssessments, setStudentAssessments] = useState<StudentAssessment[]>([]);
  const [overallMark, setOverallMark] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchAssessments = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/assessment`, {
          params: { professorId, moduleCode },
        });
        setAssessments(response.data);
      } catch (error) {
        showError(error, setError, "Error fetching assessments");
        console.error("Error fetching assessments:", error);
      }
    };

    const fetchStudentAssessments = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/student-assessment/module`, {
          params: { moduleCode, professorId },
        });
        setStudentAssessments(response.data);
      } catch (error) {
        showError(error, setError, "Error fetching student results");

        console.error("Error fetching student results:", error);
      }
    };

    const fetchOverallMark = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/module/mark`, {
          params: { moduleCode, studentId },
        });
        setOverallMark(response.data);
      } catch (error) {
        showError(error, setError, "Error fetching overall mark");
        console.error("Error fetching overall mark:", error);
      }
    };

    fetchAssessments();
    fetchStudentAssessments();
    fetchOverallMark();
  }, [moduleCode, professorId, studentId]);

  const getStudentScore = (assessmentId: number) => {
    const studentAssessment = studentAssessments.find(sa => sa.assessmentId === assessmentId && sa.studentId === parseInt(studentId as string));
    return studentAssessment ? studentAssessment.score : "N/A";
  };

  return (
    <div>
      <h2>Results for Student {studentId} in Module {moduleCode}</h2>
      {error && <Alert severity="error">{error}</Alert>}
      {overallMark !== null && <h3>Overall Mark: {overallMark}</h3>}
      <List>
        {assessments.map((assessment) => (
          <ListItem key={assessment.id}>
            <ListItemText primary={assessment.name} secondary={`Score: ${getStudentScore(assessment.id)} / 100`} />
          </ListItem>
        ))}
      </List>
    </div>
  );
};

export default StudentResultsPage;