import React, { useEffect, useState } from "react";
import axios from "axios";
import { useParams, useLocation } from "react-router-dom";
import { API_ENDPOINT } from "./config";
import { List, ListItem, ListItemText, Button, TextField, Alert, Dialog, DialogActions, DialogContent, DialogTitle } from "@mui/material";
import { showError } from "./Error";

interface StudentAssessment {
  id: number;
  score: number;
  individualFeedback: string;
  registrationId: number;
  assessmentId: number;
}

const StudentAssessmentsPage = () => {
  const { moduleCode, assessmentId } = useParams<{ moduleCode: string; assessmentId: string }>();
  const location = useLocation();
  const queryParams = new URLSearchParams(location.search);
  const professorId = queryParams.get("professorId");
  const [studentAssessments, setStudentAssessments] = useState<StudentAssessment[]>([]);
  const [newStudentAssessment, setNewStudentAssessment] = useState<StudentAssessment>({
    id: 0,
    score: 0,
    individualFeedback: "",
    registrationId: 0,
    assessmentId: assessmentId ? parseInt(assessmentId as string) : 0,
  });
  const [editStudentAssessment, setEditStudentAssessment] = useState<StudentAssessment | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [open, setOpen] = useState(false);

  useEffect(() => {
    const fetchStudentAssessments = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/student-assessment/module`, {
          params: { moduleCode, professorId },
        });
        setStudentAssessments(response.data.filter((sa: StudentAssessment) => sa.assessmentId === parseInt(assessmentId as string)));
      } catch (error) {
        showError(error, setError, "Error fetching student results");
        console.error("Error fetching student results:", error);
      }
    };

    fetchStudentAssessments();
  }, [moduleCode, professorId, assessmentId]);

  const handleAddStudentAssessment = async () => {
    try {
      const response = await axios.post(`${API_ENDPOINT}/student-assessment/add?professorId=${professorId}`, {
        ...newStudentAssessment,
      });
      setStudentAssessments([...studentAssessments, response.data]);
      setNewStudentAssessment({
        id: 0,
        score: 0,
        individualFeedback: "",
        registrationId: 0,
        assessmentId: assessmentId ? parseInt(assessmentId as string) : 0,
      });
      window.location.reload();
    } catch (error) {
      showError(error, setError, "Error adding student result");
      console.error("Error adding student result:", error);
    }
  };

  const handleEditStudentAssessment = async () => {
    if (editStudentAssessment) {
      try {
        const response = await axios.put(`${API_ENDPOINT}/student-assessment/update?professorId=${professorId}`, {
          ...editStudentAssessment,
        });
        setStudentAssessments(
          studentAssessments.map((sa) =>
            sa.id === editStudentAssessment.id ? response.data : sa
          )
        );
        setEditStudentAssessment(null);
        setOpen(false);
      } catch (error) {
        showError(error, setError, "Error updating student result");
        console.error("Error updating student result:", error);
      }
    }
  };

  const handleDeleteStudentAssessment = async (studentAssessmentId: number) => {
    try {
      await axios.delete(`${API_ENDPOINT}/student-assessment/delete`, {
        params: { studentAssessmentId, professorId },
      });
      setStudentAssessments(studentAssessments.filter((sa) => sa.id !== studentAssessmentId));
    } catch (error) {
      showError(error, setError, "Error deleting student result");
      console.error("Error deleting student result:", error);
    }
  };

  const handleClickOpen = (studentAssessment: StudentAssessment) => {
    setEditStudentAssessment(studentAssessment);
    setOpen(true);
  };

  const handleClose = () => {
    setOpen(false);
    setEditStudentAssessment(null);
  };

  return (
    <div>
      <h2>Student Results for {assessmentId} in {moduleCode}</h2>
      {error && <Alert severity="error">{error}</Alert>}
      <List>
        {studentAssessments.map((studentAssessment) => (
          <ListItem key={studentAssessment.id}>
            <ListItemText primary={`Registration ID: ${studentAssessment.registrationId}, Score: ${studentAssessment.score}, Feedback: ${studentAssessment.individualFeedback}`} />
            <Button onClick={() => handleClickOpen(studentAssessment)}>Edit</Button>
            <Button onClick={() => handleDeleteStudentAssessment(studentAssessment.id)}>Delete</Button>
          </ListItem>
        ))}
      </List>
      <h3>Add New Student Result</h3>
      <TextField
        label="Registration ID"
        type="number"
        value={newStudentAssessment.registrationId}
        onChange={(e) => setNewStudentAssessment({ ...newStudentAssessment, registrationId: Number(e.target.value) })}
      />
      <TextField
        label="Score"
        type="number"
        value={newStudentAssessment.score}
        onChange={(e) => setNewStudentAssessment({ ...newStudentAssessment, score: Number(e.target.value) })}
      />
      <TextField
        label="Feedback"
        value={newStudentAssessment.individualFeedback}
        onChange={(e) => setNewStudentAssessment({ ...newStudentAssessment, individualFeedback: e.target.value })}
      />
      <Button onClick={handleAddStudentAssessment}>Add Student Result</Button>

      <Dialog open={open} onClose={handleClose}>
        <DialogTitle>Edit Student Result</DialogTitle>
        <DialogContent>
          <TextField
            label="Registration ID"
            type="number"
            value={editStudentAssessment?.registrationId}
            onChange={(e) => setEditStudentAssessment({ ...editStudentAssessment, registrationId: Number(e.target.value) } as StudentAssessment)}
            fullWidth
            disabled
          />
          <TextField
            label="Score"
            type="number"
            value={editStudentAssessment?.score}
            onChange={(e) => setEditStudentAssessment({ ...editStudentAssessment, score: Number(e.target.value) } as StudentAssessment)}
            fullWidth
          />
          <TextField
            label="Feedback"
            value={editStudentAssessment?.individualFeedback}
            onChange={(e) => setEditStudentAssessment({ ...editStudentAssessment, individualFeedback: e.target.value } as StudentAssessment)}
            fullWidth
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={handleClose}>Cancel</Button>
          <Button onClick={handleEditStudentAssessment}>Save</Button>
        </DialogActions>
      </Dialog>
    </div>
  );
};

export default StudentAssessmentsPage;