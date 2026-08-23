import { useEffect, useState } from "react";
import { useParams, Link, useLocation } from "react-router-dom";
import axios from "axios";
import { List, ListItem, ListItemButton, ListItemText, Alert } from "@mui/material";
import { Outlet } from "react-router-dom";
import { API_ENDPOINT } from "./config";

interface Statistics {
  average: number;
  min: number;
  max: number;
}

const ModulePage = () => {
  const { moduleCode } = useParams<{ moduleCode: string }>();
  const location = useLocation();
  const queryParams = new URLSearchParams(location.search);
  const professorId = queryParams.get("professorId");

  const [stats, setStats] = useState<Statistics | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchStats = async () => {
      if (professorId && moduleCode) {
        try {
          const response = await axios.get(`${API_ENDPOINT}/module/stats`, {
            params: {
              professorId: parseInt(professorId, 10),
              moduleCode: moduleCode,
            },
          });
          setStats(response.data);
          setError(null); // Reset error state if fetch is successful
        } catch (error: unknown) {
          const message = axios.isAxiosError(error) ? error.response?.data?.message : undefined;
          setError(message || "Error fetching statistics");
          setStats(null); // Clear stats on error
          console.error("Error fetching statistics:", error);
        }
      }
    };

    fetchStats();
  }, [professorId, moduleCode]);

  return (
      <div>
        <h2>Module: {moduleCode}</h2>
        {error && <Alert severity="error">{error}</Alert>}
        {stats && (
            <div>
              <h3>Statistics:</h3>
              <p>Average: {stats.average}</p>
              <p>Minimum: {stats.min}</p>
              <p>Maximum: {stats.max}</p>
            </div>
        )}
        <nav>
          <List>
            <ListItem disablePadding>
              <ListItemButton component={Link} to={`assessments?professorId=${professorId}`}>
                <ListItemText primary="View Assessments" />
              </ListItemButton>
            </ListItem>
            <ListItem disablePadding>
              <ListItemButton component={Link} to={`students?professorId=${professorId}`}>
                <ListItemText primary="View Students" />
              </ListItemButton>
            </ListItem>
          </List>
        </nav>
        <Outlet />
      </div>
  );

};

export default ModulePage;
