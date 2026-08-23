import { useEffect, useState } from "react";
import axios from "axios";
import { useParams, useLocation, Link } from "react-router-dom";
import { API_ENDPOINT } from "./config";
import { List, ListItem, ListItemButton, ListItemText, Alert } from "@mui/material";
import { Outlet } from "react-router-dom";
import { showError } from "./Error";

interface Student {
  id: number;
  accountType: string;
  firstName: string | null;
  lastName: string | null;
  userName: string | null;
  email: string | null;
}

const StudentsPage = () => {
  const { moduleCode } = useParams<{ moduleCode: string }>();
  const location = useLocation();
  const queryParams = new URLSearchParams(location.search);
  const professorId = queryParams.get("professorId");
  const [students, setStudents] = useState<Student[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchStudents = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/registration/module`, {
          params: { moduleCode, accountId: professorId },
        });
        setStudents(response.data);
      } catch (error) {
        showError(error, setError, "Error fetching students");
        console.error("Error fetching students:", error);
      }
    };

    fetchStudents();
  }, [moduleCode, professorId]);

  return (
    <div>
      <h2>Students Enrolled in {moduleCode}</h2>
      {error && <Alert severity="error">{error}</Alert>}
      <List>
        {students.map((student) => (
          <ListItem key={student.id} disablePadding>
            <ListItemButton component={Link} to={`${student.id}/results?professorId=${professorId}`}>
              <ListItemText primary={`${student.firstName} ${student.lastName}`} secondary={student.email} />
            </ListItemButton>
          </ListItem>
        ))}
      </List>
      <Outlet />
    </div>
  );
};

export default StudentsPage;