import { Link, Outlet } from "react-router-dom";
import { List, ListItem, ListItemButton, ListItemText } from "@mui/material";

const AdminPage = () => {
  return (
      <div>
        <h2>Welcome, Admin!</h2>
        <nav>
          <List>
            <ListItem disablePadding>
              <ListItemButton component={Link} to="modules">
                <ListItemText primary="Modules" />
              </ListItemButton>
            </ListItem>
            <ListItem disablePadding>
              <ListItemButton component={Link} to="courses">
                <ListItemText primary="Courses" />
              </ListItemButton>
            </ListItem>
            <ListItem disablePadding>
              <ListItemButton component={Link} to="accounts">
                <ListItemText primary="Accounts" />
              </ListItemButton>
            </ListItem>
          </List>
        </nav>
        <Outlet />
      </div>
  );
};

export default AdminPage;