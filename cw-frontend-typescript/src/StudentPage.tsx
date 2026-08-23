import { useEffect, useState } from "react";
import axios from "axios";
import { API_ENDPOINT } from "./config";
import { Link } from "react-router-dom";
import { List, ListItem, ListItemButton, ListItemText, Alert } from "@mui/material";
import { Outlet } from "react-router-dom";
import { showError } from "./Error";

interface Module {
  code: string;
  name: string;
  courseName: string;
  moduleNonCondonable: boolean;
  moduleLeadId: number;
}

const StudentPage = () => {
  const [modules, setModules] = useState<Module[]>([]);
  const [error, setError] = useState<string | null>(null);
  const studentId = sessionStorage.getItem("studentId");

  useEffect(() => {
    const fetchModules = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/module/student`, {
          params: { studentId },
        });
        setModules(response.data);
      } catch (error: unknown) {
        showError(error, setError, "Error fetching enrolled modules."
        );
        console.error("Error fetching modules:", error);
      }
    };

    fetchModules();
  }, [studentId]);

  return (
      <div>
        <h2>Welcome, Student!</h2>
        <div>
          <h3>Your Enrolled Modules</h3>
          {error && <Alert severity="error">{error}</Alert>}
          <List>
            {modules.map((module) => (
                <ListItem key={module.code} disablePadding>
                  <ListItemButton
                      component={Link}
                      to={`/studentmodules/${module.code}/assessments`} // Updated the route
                  >
                    <ListItemText
                        primary={module.name}
                        secondary={`Code: ${module.code}`}
                    />
                  </ListItemButton>
                </ListItem>
            ))}
          </List>
        </div>
        <Outlet />
      </div>
  );
};

export default StudentPage;
