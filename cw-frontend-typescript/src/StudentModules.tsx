import React, { useEffect, useState } from "react";
import axios from "axios";
import { API_ENDPOINT } from "./config";
import { Alert } from "@mui/material";
import { showError } from "./Error";

interface Module {
  code: string;
  name: string;
  courseName: string;
  moduleNonCondonable: boolean;
  moduleLeadId: number;
}

const StudentModules = () => {
  const [modules, setModules] = useState<Module[]>([]);
  const [error, setError] = useState<string | null>(null);
  const studentId = sessionStorage.getItem("studentId");

  useEffect(() => {
    const fetchStudentModules = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/module/student`, {
          params: { studentId },
        });
        setModules(response.data);
      } catch (error) {
        showError(error, setError, "Error fetching modules");
        console.error("Error fetching modules:", error);
      }
    };

    fetchStudentModules();
  }, [studentId]);

  return (
      <div>
        <h2>Your Modules</h2>
        {error && <Alert severity="error">{error}</Alert>}
        <ul>
          {modules.map((module) => (
              <li
                  key={module.code}
                  style={{
                    display: "flex",
                    alignItems: "flex-start",
                    justifyContent: "space-between",
                    flexDirection: "column",
                    marginBottom: "10px",
                    padding: "10px",
                    border: "1px solid #ccc",
                    borderRadius: "5px",
                    width: "100%",
                  }}
              >
                <div>
                  <strong>Code:</strong> {module.code}
                </div>
                <div>
                  <strong>Name:</strong> {module.name}
                </div>
                <div>
                  <strong>Course Name:</strong> {module.courseName}
                </div>
                <div>
                  <strong>Non-Condonable:</strong>{" "}
                  {module.moduleNonCondonable ? "Yes" : "No"}
                </div>
                <div>
                  <strong>Module Lead ID:</strong> {module.moduleLeadId}
                </div>
              </li>
          ))}
        </ul>
        {modules.length === 0 && !error && <p>You are not enrolled in any modules.</p>}
      </div>
  );
};

export default StudentModules;
