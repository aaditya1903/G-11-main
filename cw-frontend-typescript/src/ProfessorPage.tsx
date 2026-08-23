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
  moduleNonCondonable: boolean;
  courseName: string;
  moduleLeadId: number;
}

const ProfessorPage = () => {
  const [modules, setModules] = useState<Module[]>([]);
  const [error, setError] = useState<string | null>(null);
  const professorId = sessionStorage.getItem("professorId");

  useEffect(() => {
    const fetchModules = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/module/professor`, {
          params: { professorId },
        });
        setModules(response.data);
      } catch (error) {
        showError(error, setError, "Error fetching modules");
        console.error("Error fetching modules:", error);
      }
    };

    fetchModules();
  }, [professorId]);

  return (
    <div>
      <h2>Welcome, Professor!</h2>
      {error && <Alert severity="error">{error}</Alert>}
      <List>
        {modules.map((module) => (
          <ListItem key={module.code} disablePadding>
            <ListItemButton component={Link} to={`module/${module.code}?professorId=${professorId}`}>
              <ListItemText primary={module.name} secondary={module.code} />
            </ListItemButton>
          </ListItem>
        ))}
      </List>
      <Outlet />
    </div>
  );
};

export default ProfessorPage;