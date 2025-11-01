import React, { useEffect, useState } from "react";
import axios from "axios";
import { API_ENDPOINT } from "./config";
import { Button, Select, MenuItem, Dialog, DialogActions, DialogContent, DialogTitle, Alert } from "@mui/material";
import { showError } from "./Error";

interface Account {
  id: number;
  userName: string;
  email: string;
  firstName: string;
  lastName: string;
  accountType: string;
}

interface Module {
  code: string;
  name: string;
  moduleNonCondonable: boolean;
  courseName: string;
  moduleLeadId: number;
}

interface Registration {
  id: number;
  moduleCode: string;
  moduleName: string;
}

const AdminAccounts = () => {
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [modules, setModules] = useState<Module[]>([]);
  const [selectedModule, setSelectedModule] = useState<string>("");
  const [open, setOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [selectedAccountId, setSelectedAccountId] = useState<number | null>(null);
  const [registrations, setRegistrations] = useState<Registration[]>([]);
  const [viewRegistrationsOpen, setViewRegistrationsOpen] = useState(false);
  const [professorModules, setProfessorModules] = useState<Module[]>([]);
  const [viewProfessorModulesOpen, setViewProfessorModulesOpen] = useState(false);
  const adminId = sessionStorage.getItem("adminId");

  useEffect(() => {
    const fetchAccounts = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/account`, {
          params: { adminId },
        });
        setAccounts(response.data);
      } catch (error) {
        showError(error, setError, "Error fetching accounts");
        console.error("Error fetching accounts:", error);
      }
    };

    const fetchModules = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/module`, {
          params: { adminId },
        });
        setModules(response.data);
      } catch (error) {
        showError(error, setError, "Error fetching modules");
        console.error("Error fetching modules:", error);
      }
    };

    fetchAccounts();
    fetchModules();
  }, [adminId]);

  const handleAccountTypeChange = async (accountId: number, newType: string) => {
    try {
      await axios.put(
        `${API_ENDPOINT}/account/update/type?targetAccountId=${accountId}&newType=${newType}&adminId=${adminId}`
      );
      setAccounts(
        accounts.map((account) =>
          account.id === accountId ? { ...account, accountType: newType } : account
        )
      );
    } catch (error) {
      showError(error, setError, "Error updating account type");
      console.error("Error updating account type:", error);
    }
  };

  const handleRegisterStudent = (accountId: number) => {
    setSelectedAccountId(accountId);
    setOpen(true);
  };

  const handleRegisterToModule = async () => {
    if (selectedAccountId && selectedModule) {
      try {
        await axios.post(
          `${API_ENDPOINT}/registration/add?adminId=${adminId}&studentId=${selectedAccountId}&moduleCode=${selectedModule}`
        );
        setOpen(false);
        setSelectedAccountId(null);
        setSelectedModule("");
      } catch (error) {
        showError(error, setError, "Error registering student to module");
        console.error("Error registering student to module:", error);
      }
    }
  };

  const handleViewRegistrations = async (accountId: number) => {
    try {
      const response = await axios.get(`${API_ENDPOINT}/registration/student`, {
        params: { studentId: accountId, adminId },
      });
      setRegistrations(response.data);
      setViewRegistrationsOpen(true);
    } catch (error) {
      showError(error, setError, "Error fetching registrations");
      console.error("Error fetching registrations:", error);
    }
  };

  const handleDeleteRegistration = async (registrationId: number) => {
    try {
      await axios.delete(`${API_ENDPOINT}/registration/delete`, {
        params: { registrationId, adminId },
      });
      setRegistrations(registrations.filter((registration) => registration.id !== registrationId));
    } catch (error) {
      showError(error, setError, "Error deleting registration");
      console.error("Error deleting registration:", error);
    }
  };

  const handleViewProfessorModules = async (professorId: number) => {
    try {
      const response = await axios.get(`${API_ENDPOINT}/module/professor`, {
        params: { professorId },
      });
      setProfessorModules(response.data);
      setViewProfessorModulesOpen(true);
    } catch (error) {
      showError(error, setError, "Error fetching professor modules");
      console.error("Error fetching professor modules:", error);
    }
  };

  const handleClose = () => {
    setOpen(false);
    setSelectedAccountId(null);
    setSelectedModule("");
  };

  const handleViewRegistrationsClose = () => {
    setViewRegistrationsOpen(false);
    setRegistrations([]);
  };

  const handleViewProfessorModulesClose = () => {
    setViewProfessorModulesOpen(false);
    setProfessorModules([]);
  };

  return (
    <div>
      <h2>Admin Accounts Page</h2>
      {error && <Alert severity="error">{error}</Alert>}
      <ul>
        {accounts.map((account) => (
          <li
            key={account.id}
            style={{
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
              flexDirection: "column",
              marginBottom: "10px",
              padding: "10px",
              border: "1px solid #ccc",
              borderRadius: "5px",
            }}
          >
            <div>
              <strong>ID:</strong> {account.id}
            </div>
            <div>
              <strong>Username:</strong> {account.userName}
            </div>
            <div>
              <strong>Email:</strong> {account.email}
            </div>
            <div>
              <strong>First Name:</strong> {account.firstName}
            </div>
            <div>
              <strong>Last Name:</strong> {account.lastName}
            </div>
            <div>
              <strong>Account Type:</strong>
              <Select
                value={account.accountType}
                onChange={(e) => handleAccountTypeChange(account.id, e.target.value as string)}
                style={{ marginLeft: "10px" }}
              >
                <MenuItem value="ADMIN">ADMIN</MenuItem>
                <MenuItem value="STUDENT">STUDENT</MenuItem>
                <MenuItem value="PROFESSOR">PROFESSOR</MenuItem>
              </Select>
            </div>
            {account.accountType === "STUDENT" && (
              <div>
                <Button onClick={() => handleRegisterStudent(account.id)}>Register to Module</Button>
                <Button onClick={() => handleViewRegistrations(account.id)}>View Registrations</Button>
              </div>
            )}
            {account.accountType === "PROFESSOR" && (
              <div>
                <Button onClick={() => handleViewProfessorModules(account.id)}>View Modules</Button>
              </div>
            )}
          </li>
        ))}
      </ul>

      <Dialog open={open} onClose={handleClose}>
        <DialogTitle>Register Student to Module</DialogTitle>
        <DialogContent>
          <Select
            value={selectedModule}
            onChange={(e) => setSelectedModule(e.target.value as string)}
            fullWidth
          >
            {modules.map((module) => (
              <MenuItem key={module.code} value={module.code}>
                {module.name}
              </MenuItem>
            ))}
          </Select>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleClose}>Cancel</Button>
          <Button onClick={handleRegisterToModule}>Register</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={viewRegistrationsOpen} onClose={handleViewRegistrationsClose}>
        <DialogTitle>Student Registrations</DialogTitle>
        <DialogContent>
          <ul>
            {registrations.map((registration) => (
              <li key={registration.id}>
                {registration.moduleName} ({registration.moduleCode})
                <Button onClick={() => handleDeleteRegistration(registration.id)}>Delete</Button>
              </li>
            ))}
          </ul>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleViewRegistrationsClose}>Close</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={viewProfessorModulesOpen} onClose={handleViewProfessorModulesClose} maxWidth="sm" fullWidth>
        <DialogTitle>Modules Led by Professor</DialogTitle>
        <DialogContent dividers>
          <ul>
            {professorModules.map((module) => (
              <li key={module.code}>
                {module.name} ({module.code})
              </li>
            ))}
          </ul>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleViewProfessorModulesClose}>Close</Button>
        </DialogActions>
      </Dialog>
    </div>
  );
};

export default AdminAccounts;