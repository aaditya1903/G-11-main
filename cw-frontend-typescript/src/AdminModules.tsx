import React, { useEffect, useState } from "react";
import axios from "axios";
import { API_ENDPOINT } from "./config";
import { Button, TextField, Select, MenuItem, Dialog, DialogActions, DialogContent, DialogTitle, Alert } from "@mui/material";
import { showError } from "./Error";

interface Module {
  code: string;
  name: string;
  courseName: string;
  moduleNonCondonable: boolean;
  moduleLeadId: number;
}

interface Student {
  id: number;
  accountType: string;
  firstName: string | null;
  lastName: string | null;
  userName: string | null;
  email: string | null;
}

const AdminModules = () => {
  const [modules, setModules] = useState<Module[]>([]);
  const [newModule, setNewModule] = useState<Module>({
    code: "",
    name: "",
    courseName: "",
    moduleNonCondonable: false,
    moduleLeadId: -1,
  });
  const [editModule, setEditModule] = useState<Module | null>(null);
  const [open, setOpen] = useState(false);
  const [viewRegistrationsOpen, setViewRegistrationsOpen] = useState(false);
  const [students, setStudents] = useState<Student[]>([]);
  const [selectedModuleCode, setSelectedModuleCode] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const adminId = sessionStorage.getItem("adminId");

  useEffect(() => {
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

    fetchModules();
  }, [adminId]);

  const handleAddModule = async () => {
    try {
      const moduleData = {
        code: newModule.code,
        name: newModule.name,
        moduleNonCondonable: newModule.moduleNonCondonable,
        courseName: newModule.courseName,
        moduleLeadId: newModule.moduleLeadId,
      };
      const response = await axios.post(
        `${API_ENDPOINT}/module/add?adminId=${adminId}`,
        moduleData
      );
      setModules([...modules, response.data]);
      setNewModule({
        code: "",
        name: "",
        courseName: "",
        moduleNonCondonable: false,
        moduleLeadId: 0,
      });
    } catch (error) {
      showError(error, setError, "Error adding module");
      console.error("Error adding module:", error);
    }
  };

  const handleEditModule = async () => {
    if (editModule) {
      try {
        const moduleData = {
          code: editModule.code,
          name: editModule.name,
          moduleNonCondonable: editModule.moduleNonCondonable,
          courseName: editModule.courseName,
          moduleLeadId: editModule.moduleLeadId,
        };
        const response = await axios.put(
          `${API_ENDPOINT}/module/update?adminId=${adminId}`,
          moduleData
        );
        setModules(
          modules.map((module) =>
            module.code === editModule.code ? response.data : module
          )
        );
        setEditModule(null);
        setOpen(false);
      } catch (error) {
        showError(error, setError, "Error editing module");
        console.error("Error editing module:", error);
      }
    }
  };

  const handleDeleteModule = async (moduleCode: string) => {
    try {
      await axios.delete(
        `${API_ENDPOINT}/module/delete?adminId=${adminId}&moduleCode=${encodeURIComponent(moduleCode)}`
      );
      setModules(modules.filter((module) => module.code !== moduleCode));
    } catch (error) {
      showError(error, setError, "Error deleting module");
      console.error("Error deleting module:", error);
    }
  };

  const handleClickOpen = (module: Module) => {
    setEditModule(module);
    setOpen(true);
  };

  const handleClose = () => {
    setOpen(false);
    setEditModule(null);
  };

  const handleViewRegistrations = async (moduleCode: string) => {
    try {
      const response = await axios.get(`${API_ENDPOINT}/registration/module`, {
        params: { moduleCode, accountId: adminId },
      });
      setStudents(response.data);
      setSelectedModuleCode(moduleCode);
      setViewRegistrationsOpen(true);
    } catch (error) {
      showError(error, setError, "Error fetching registrations");
      console.error("Error fetching registrations:", error);
    }
  };

  const handleViewRegistrationsClose = () => {
    setViewRegistrationsOpen(false);
    setStudents([]);
    setSelectedModuleCode(null);
  };

  return (
    <div>
      <h2>Admin Modules Page</h2>
      {error && <Alert severity="error">{error}</Alert>}
      <ul>
        {modules.map((module) => (
          <li
            key={module.code}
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
              <strong>Code:</strong> {module.code}
            </div>
            <div>
              <strong>Name:</strong> {module.name}
            </div>
            <div>
              <strong>Module Non-Condonable:</strong> {module.moduleNonCondonable ? "Yes" : "No"}
            </div>
            <div>
              <strong>Course Name:</strong> {module.courseName}
            </div>
            <div>
              <strong>Module Lead ID:</strong> {module.moduleLeadId}
            </div>
            <div>
              <Button onClick={() => handleClickOpen(module)}>Edit</Button>
              <Button onClick={() => handleDeleteModule(module.code)}>Delete</Button>
              <Button onClick={() => handleViewRegistrations(module.code)}>View Registrations</Button>
            </div>
          </li>
        ))}
      </ul>
      <h3>Add New Module</h3>
      <TextField
        label="Code"
        value={newModule.code}
        onChange={(e) => setNewModule({ ...newModule, code: e.target.value })}
      />
      <TextField
        label="Name"
        value={newModule.name}
        onChange={(e) => setNewModule({ ...newModule, name: e.target.value })}
      />
      <TextField
        label="Course Name"
        value={newModule.courseName}
        onChange={(e) => setNewModule({ ...newModule, courseName: e.target.value })}
      />
      <TextField
        label="Module Lead ID"
        type="number"
        value={newModule.moduleLeadId}
        onChange={(e) => setNewModule({ ...newModule, moduleLeadId: Number(e.target.value) })}
      />
      <Select
        value={newModule.moduleNonCondonable ? "Yes" : "No"}
        onChange={(e) =>
          setNewModule({ ...newModule, moduleNonCondonable: e.target.value === "Yes" })
        }
      >
        <MenuItem value="Yes">Yes</MenuItem>
        <MenuItem value="No">No</MenuItem>
      </Select>
      <Button onClick={handleAddModule}>Add Module</Button>

      <Dialog open={open} onClose={handleClose}>
        <DialogTitle>Edit Module</DialogTitle>
        <DialogContent>
          <TextField
            label="Code"
            value={editModule?.code}
            onChange={(e) => setEditModule({ ...editModule, code: e.target.value } as Module)}
            fullWidth
            disabled
          />
          <TextField
            label="Name"
            value={editModule?.name}
            onChange={(e) => setEditModule({ ...editModule, name: e.target.value } as Module)}
            fullWidth
          />
          <TextField
            label="Course Name"
            value={editModule?.courseName}
            onChange={(e) => setEditModule({ ...editModule, courseName: e.target.value } as Module)}
            fullWidth
          />
          <TextField
            label="Module Lead ID"
            type="number"
            value={editModule?.moduleLeadId}
            onChange={(e) => setEditModule({ ...editModule, moduleLeadId: Number(e.target.value) } as Module)}
            fullWidth
          />
          <Select
            value={editModule?.moduleNonCondonable ? "Yes" : "No"}
            onChange={(e) =>
              setEditModule({ ...editModule, moduleNonCondonable: e.target.value === "Yes" } as Module)
            }
            fullWidth
          >
            <MenuItem value="Yes">Yes</MenuItem>
            <MenuItem value="No">No</MenuItem>
          </Select>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleClose}>Cancel</Button>
          <Button onClick={handleEditModule}>Save</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={viewRegistrationsOpen} onClose={handleViewRegistrationsClose} maxWidth="sm" fullWidth>
        <DialogTitle>Students Registered in Module {selectedModuleCode}</DialogTitle>
        <DialogContent dividers>
          <ul>
            {students.map((student) => (
              <li key={student.id}>
                {student.firstName} {student.lastName} ({student.email})
              </li>
            ))}
          </ul>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleViewRegistrationsClose}>Close</Button>
        </DialogActions>
      </Dialog>
    </div>
  );
};

export default AdminModules;