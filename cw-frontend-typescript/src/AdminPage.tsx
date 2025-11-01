import React from "react";
import { Link, Outlet } from "react-router-dom";
import { List, ListItem, ListItemText } from "@mui/material";

const AdminPage = () => {
  return (
      <div>
        <h2>Welcome, Admin!</h2>
        <nav>
          <List>
            <ListItem button component={Link} to="modules">
              <ListItemText primary="Modules" />
            </ListItem>
            <ListItem button component={Link} to="courses">
              <ListItemText primary="Courses" />
            </ListItem>
            <ListItem button component={Link} to="accounts">
              <ListItemText primary="Accounts" />
            </ListItem>
          </List>
        </nav>
        <Outlet />
      </div>
  );
};

export default AdminPage;