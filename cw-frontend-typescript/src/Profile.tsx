import React, { useState, useEffect } from "react";
import axios from "axios";
import { API_ENDPOINT } from "./config";
import { Alert, Button, TextField, Dialog, DialogActions, DialogContent, DialogTitle } from "@mui/material";
import { showError } from "./Error";

interface Account {
  id: number;
  userName: string;
  email: string;
  firstName: string;
  lastName: string;
  accountType: string;
}

const Profile = () => {
  const [account, setAccount] = useState<Account | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isEditing, setIsEditing] = useState<boolean>(false);
  const [editAccount, setEditAccount] = useState<Account | null>(null);
  const [passwordDialogOpen, setPasswordDialogOpen] = useState<boolean>(false);
  const [credentialsDialogOpen, setCredentialsDialogOpen] = useState<boolean>(false);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState<boolean>(false);
  const [oldPassword, setOldPassword] = useState<string>("");
  const [newPassword, setNewPassword] = useState<string>("");
  const [username, setUsername] = useState<string>("");
  const [password, setPassword] = useState<string>("");

  useEffect(() => {
    const fetchAccount = () => {
      const accountInfo = sessionStorage.getItem("accountInfo");
      if (accountInfo) {
        const parsedAccount = JSON.parse(accountInfo);
        setAccount(parsedAccount);
        setEditAccount(parsedAccount);
      }
    };

    fetchAccount();
  }, []);

  const handleEdit = () => {
    setIsEditing(true);
  };

  const handleSave = () => {
    setCredentialsDialogOpen(true);
  };

  const handleSaveWithCredentials = async () => {
    try {
      await axios.put(`${API_ENDPOINT}/account/update?username=${username}&password=${password}`, {
        ...editAccount
      });
      setAccount(editAccount);
      setIsEditing(false);
      setCredentialsDialogOpen(false);
    } catch (error: any) {
      showError(error, setError, "Error updating account");

      console.error("Error updating account:", error);
    }
  };

  const handleCancel = () => {
    setEditAccount(account);
    setIsEditing(false);
  };

  const handlePasswordChange = async () => {
    try {
      await axios.put(`${API_ENDPOINT}/account/update?username=${account?.userName}&password=${oldPassword}`, {
        id: account?.id,
        password: newPassword,
      });
      setPasswordDialogOpen(false);
      setOldPassword("");
      setNewPassword("");
    } catch (error) {
      showError(error, setError, "Error changing password");
      console.error("Error changing password:", error);
    }
  };

  const handleDelete = () => {
    setDeleteDialogOpen(true);
  };

  const handleDeleteWithCredentials = async () => {
    try {
      await axios.delete(`${API_ENDPOINT}/account/delete`, {
        params: {
          accountId: account?.id,
          username,
          password,
        },
      });
      sessionStorage.removeItem("accountInfo");
      sessionStorage.removeItem("auth");
      sessionStorage.removeItem("accountType");
      sessionStorage.removeItem("adminId");
      sessionStorage.removeItem("studentId");
      sessionStorage.removeItem("professorId");
      window.location.href = "/login";
    } catch (error: any) {
      try {
        showError(error, setError, "Error deleting account");
      } catch (error) {
        setError("Error deleting account");
      }

      console.error("Error deleting account:", error);
    }
  };

  return (
    <div>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
        <h1>Profile</h1>
        <Button variant="contained" color="secondary" onClick={handleDelete}>
          Delete Account
        </Button>
      </div>
      {error && <Alert severity="error">{error}</Alert>}

      {account && (
        <div>
          <TextField
            label="Id"
            value={editAccount?.id}
            fullWidth
            margin="normal"
            disabled
          />
          <TextField
            label="Username"
            value={editAccount?.userName}
            onChange={(e) => setEditAccount({ ...editAccount, userName: e.target.value } as Account)}
            fullWidth
            margin="normal"
            disabled={!isEditing}
          />
          <TextField
            label="Email"
            value={editAccount?.email}
            onChange={(e) => setEditAccount({ ...editAccount, email: e.target.value } as Account)}
            fullWidth
            margin="normal"
            disabled={!isEditing}
          />
          <TextField
            label="First Name"
            value={editAccount?.firstName}
            onChange={(e) => setEditAccount({ ...editAccount, firstName: e.target.value } as Account)}
            fullWidth
            margin="normal"
            disabled={!isEditing}
          />
          <TextField
            label="Last Name"
            value={editAccount?.lastName}
            onChange={(e) => setEditAccount({ ...editAccount, lastName: e.target.value } as Account)}
            fullWidth
            margin="normal"
            disabled={!isEditing}
          />
          <TextField
            label="Account Type"
            value={editAccount?.accountType}
            fullWidth
            margin="normal"
            disabled
          />
          <div style={{ display: "flex", justifyContent: "flex-end", padding: "0 16px" }}>
            {!isEditing ? (
              <Button variant="contained" color="primary" onClick={handleEdit}>
                Edit
              </Button>
            ) : (
              <>
                <Button variant="contained" color="primary" onClick={handleSave} style={{ marginRight: "8px" }}>
                  Save
                </Button>
                <Button variant="contained" color="secondary" onClick={handleCancel} style={{ marginRight: "8px" }}>
                  Cancel
                </Button>
              </>
            )}
            <Button variant="contained" color="primary" onClick={() => setPasswordDialogOpen(true)}>
              Change Password
            </Button>
          </div>
        </div>
      )}

      <Dialog open={passwordDialogOpen} onClose={() => setPasswordDialogOpen(false)}>
        <DialogTitle>Change Password</DialogTitle>
        <DialogContent>
          <TextField
            label="Old Password"
            type="password"
            value={oldPassword}
            onChange={(e) => setOldPassword(e.target.value)}
            fullWidth
            margin="normal"
          />
          <TextField
            label="New Password"
            type="password"
            value={newPassword}
            onChange={(e) => setNewPassword(e.target.value)}
            fullWidth
            margin="normal"
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setPasswordDialogOpen(false)}>Cancel</Button>
          <Button onClick={handlePasswordChange}>Save</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={credentialsDialogOpen} onClose={() => setCredentialsDialogOpen(false)}>
        <DialogTitle>Enter Credentials</DialogTitle>
        <DialogContent>
          <TextField
            label="Username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            fullWidth
            margin="normal"
          />
          <TextField
            label="Password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            fullWidth
            margin="normal"
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCredentialsDialogOpen(false)}>Cancel</Button>
          <Button onClick={handleSaveWithCredentials}>Save</Button>
        </DialogActions>
      </Dialog>

      <Dialog open={deleteDialogOpen} onClose={() => setDeleteDialogOpen(false)}>
        <DialogTitle>Enter Credentials to Delete Account</DialogTitle>
        <DialogContent>
          <TextField
            label="Username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            fullWidth
            margin="normal"
          />
          <TextField
            label="Password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            fullWidth
            margin="normal"
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteDialogOpen(false)}>Cancel</Button>
          <Button onClick={handleDeleteWithCredentials}>Delete</Button>
        </DialogActions>
      </Dialog>
    </div>
  );
};

export default Profile;