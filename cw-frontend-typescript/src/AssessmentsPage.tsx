import React, { useEffect, useState } from "react";
import axios from "axios";
import { useParams, useLocation, Link, Outlet } from "react-router-dom";
import { API_ENDPOINT } from "./config";
import { List, ListItem, ListItemText, Button, TextField, Alert, Dialog, DialogActions, DialogContent, DialogTitle } from "@mui/material";
import { showError } from "./Error";


interface Assessment {
  id: number;
  name: string;
  weight: number;
  feedback: string;
  moduleCode: string;
}

const AssessmentsPage = () => {
  const { moduleCode } = useParams<{ moduleCode: string }>();
  const location = useLocation();
  const queryParams = new URLSearchParams(location.search);
  const professorId = queryParams.get("professorId");
  const [assessments, setAssessments] = useState<Assessment[]>([]);
  const [newAssessment, setNewAssessment] = useState<Assessment>({
    id: 0,
    name: "",
    weight: 0,
    feedback: "",
    moduleCode: moduleCode || "",
  });
  const [editAssessment, setEditAssessment] = useState<Assessment | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [open, setOpen] = useState(false);
  const [assessmentStatsMap, setAssessmentStatsMap] = useState<{ [key: number]: { average: number; min: number; max: number } }>({});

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

    fetchAssessments();
  }, [moduleCode, professorId]);

  useEffect(() => {
    const fetchAllAssessmentStats = async () => {
      try {
        const statsMap: { [key: number]: { average: number; min: number; max: number } } = {};
        for (const assessment of assessments) {
          const response = await axios.get(`${API_ENDPOINT}/assessment/stats`, {
            params: { professorId, assessmentId: assessment.id },
          });
          statsMap[assessment.id] = response.data;
        }
        setAssessmentStatsMap(statsMap);
      } catch (error) {
        showError(error, setError, "Error fetching assessment stats");
        console.error("Error fetching assessment stats:", error);
      }
    };

    if (moduleCode && professorId && assessments.length > 0) {
      fetchAllAssessmentStats();
    }
  }, [moduleCode, professorId, assessments]);

  const handleAddAssessment = async () => {
    try {
      const response = await axios.post(`${API_ENDPOINT}/assessment/add?professorId=${professorId}`, {
        ...newAssessment
      });
      setAssessments([...assessments, response.data]);
      setNewAssessment({
        id: 0,
        name: "",
        weight: 0,
        feedback: "",
        moduleCode: moduleCode || "",
      });
    } catch (error) {
      showError(error, setError, "Error adding assessment");
      console.error("Error adding assessment:", error);
    }
  };

  const handleEditAssessment = async () => {
    if (editAssessment) {
      try {
        const response = await axios.put(`${API_ENDPOINT}/assessment/update?professorId=${professorId}&assessmentId=${editAssessment.id}`, {
          ...editAssessment
        });
        setAssessments(
            assessments.map((assessment) =>
                assessment.id === editAssessment.id ? response.data : assessment
            )
        );
        setEditAssessment(null);
        setOpen(false);
      } catch (error) {
        showError(error, setError, "Error updating assessment");
        console.error("Error updating assessment:", error);
      }
    }
  };

  const handleDeleteAssessment = async (assessmentId: number) => {
    try {
      await axios.delete(`${API_ENDPOINT}/assessment/delete`, {
        params: { assessmentId, professorId },
      });
      setAssessments(assessments.filter((assessment) => assessment.id !== assessmentId));
    } catch (error) {
      showError(error, setError, "Error deleting assessment");
      console.error("Error deleting assessment:", error);
    }
  };

  const handleClickOpen = (assessment: Assessment) => {
    setEditAssessment(assessment);
    setOpen(true);
  };

  const handleClose = () => {
    setOpen(false);
    setEditAssessment(null);
  };

  return (
      <div>
        <h2>Assessments for Module {moduleCode}</h2>
        {error && <Alert severity="error">{error}</Alert>}
        <List>
          {assessments.map((assessment) => (
              <ListItem key={assessment.id}>
                <ListItemText
                    primary={`Name: ${assessment.name}, Weight: ${assessment.weight}`}
                    secondary={assessment.feedback}
                />
                {assessmentStatsMap[assessment.id] && (
                    <div>
                      <p>Average: {assessmentStatsMap[assessment.id].average}</p>
                      <p>Min: {assessmentStatsMap[assessment.id].min}</p>
                      <p>Max: {assessmentStatsMap[assessment.id].max}</p>
                    </div>
                )}
                <Button onClick={() => handleClickOpen(assessment)}>Edit</Button>
                <Button onClick={() => handleDeleteAssessment(assessment.id)}>Delete</Button>
                <Button component={Link} to={`${assessment.id}/student-assessments?professorId=${professorId}`}>
                  View Student Results
                </Button>
              </ListItem>
          ))}
        </List>
        <h3>Add New Assessment</h3>
        <TextField
            label="Name"
            value={newAssessment.name}
            onChange={(e) => setNewAssessment({ ...newAssessment, name: e.target.value })}
        />
        <TextField
            label="Weight"
            type="number"
            value={newAssessment.weight}
            onChange={(e) => setNewAssessment({ ...newAssessment, weight: Number(e.target.value) })}
        />
        <TextField
            label="Feedback"
            value={newAssessment.feedback}
            onChange={(e) => setNewAssessment({ ...newAssessment, feedback: e.target.value })}
        />
        <Button onClick={handleAddAssessment}>Add Assessment</Button>

        <Dialog open={open} onClose={handleClose}>
          <DialogTitle>Edit Assessment</DialogTitle>
          <DialogContent>
            <TextField
                label="Name"
                value={editAssessment?.name}
                onChange={(e) => setEditAssessment({ ...editAssessment, name: e.target.value } as Assessment)}
                fullWidth
            />
            <TextField
                label="Weight"
                type="number"
                value={editAssessment?.weight}
                onChange={(e) => setEditAssessment({ ...editAssessment, weight: Number(e.target.value) } as Assessment)}
                fullWidth
            />
            <TextField
                label="Feedback"
                value={editAssessment?.feedback}
                onChange={(e) => setEditAssessment({ ...editAssessment, feedback: e.target.value } as Assessment)}
                fullWidth
            />
          </DialogContent>
          <DialogActions>
            <Button onClick={handleClose}>Cancel</Button>
            <Button onClick={handleEditAssessment}>Save</Button>
          </DialogActions>
        </Dialog>
        <Outlet />
      </div>
  );
};

export default AssessmentsPage;
