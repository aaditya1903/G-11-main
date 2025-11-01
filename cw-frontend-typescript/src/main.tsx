import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { createBrowserRouter, RouterProvider, Outlet, Navigate } from "react-router-dom";
import "@fontsource/roboto/300.css";
import "@fontsource/roboto/400.css";
import "@fontsource/roboto/500.css";
import Login from "./login/Login";
import Register from "./Register";
import ProtectedRoute from "./ProtectedRoute";
import AdminPage from "./AdminPage";
import AdminModules from "./AdminModules";
import AdminCourses from "./AdminCourses";
import AdminAccounts from "./AdminAccounts";
import StudentPage from "./StudentPage";
import ProfessorPage from "./ProfessorPage";
import ModulePage from "./ModulePage";
import StudentsPage from "./StudentsPage";
import StudentResultsPage from "./StudentResultsPage";
import AssessmentsPage from "./AssessmentsPage";
import StudentAssessmentsPage from "./StudentAssessmentsPage";
import StudentModuleAssessments from "./StudentModuleAssessments";
import NavBar from "./NavBar";
import Profile from "./Profile";
import "./styles.css";

// Layout Component
const Layout = () => {
  return (
      <div>
        <NavBar /> {/* NavBar displayed on all pages */}
        <main style={{ marginLeft: "80px", marginRight: "80px" }}>
          <Outlet /> {/* Nested routes rendered here */}
        </main>
      </div>
  );
};

const LayoutNoNavBar = () => {
  return (
      <div>
        <main style={{ marginLeft: "80px", marginRight: "80px" }}>
          <Outlet /> {/* Nested routes rendered here */}
        </main>
      </div>
  );
};

// Component to redirect to the login or profile page based on the authentication state
const IndexRedirect = () => {
  const isLoggedIn = localStorage.length > 0; // If localStorage is not empty, user is considered logged in
  return isLoggedIn ? <Navigate to="/profile" replace /> : <Navigate to="/login" replace />;
};

// Router Configuration
const router = createBrowserRouter([
  {
    element: <LayoutNoNavBar />, // Apply Layout with NavBar
    children: [
      { path: "/", element: <IndexRedirect /> }, // Root path redirection
      { path: "/login", element: <Login /> },
      { path: "/register", element: <Register /> },
    ],
  },
  {
    element: <Layout />, // Apply Layout with NavBar
    children: [
      { path: "/profile", element: <ProtectedRoute element={<Profile />} /> },
      {
        path: "/admin",
        element: <ProtectedRoute element={<AdminPage />} />,
        children: [
          { path: "modules", element: <AdminModules /> },
          { path: "courses", element: <AdminCourses /> },
          { path: "accounts", element: <AdminAccounts /> },
        ],
      },
      {
        path: "/student",
        element: <ProtectedRoute element={<StudentPage />} />,
      },
      {
        path: "/studentmodules/:moduleCode/assessments",
        element: <ProtectedRoute element={<StudentModuleAssessments />} />,
      },
      {
        path: "/professor",
        element: <ProtectedRoute element={<ProfessorPage />} />,
        children: [
          { path: "module/:moduleCode", element: <ProtectedRoute element={<ModulePage />} /> },
          { path: "module/:moduleCode/students", element: <ProtectedRoute element={<StudentsPage />} /> },
          { path: "module/:moduleCode/students/:studentId/results", element: <ProtectedRoute element={<StudentResultsPage />} /> },
          { path: "module/:moduleCode/assessments", element: <ProtectedRoute element={<AssessmentsPage />} /> },
          {
            path: "module/:moduleCode/assessments/:assessmentId/student-assessments",
            element: <ProtectedRoute element={<StudentAssessmentsPage />} />,
          },
        ],
      },
    ],
  },
]);

// Render Application
createRoot(document.getElementById("root")!).render(
    <StrictMode>
      <RouterProvider router={router} />
    </StrictMode>
);
