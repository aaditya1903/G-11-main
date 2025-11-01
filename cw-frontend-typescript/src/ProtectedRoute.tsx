import React from "react";
import { Navigate } from "react-router-dom";

const ProtectedRoute = ({ element }: { element: JSX.Element }) => {
  const isAuthenticated = sessionStorage.getItem("auth") === "true";
  return isAuthenticated ? element : <Navigate to="/login" />;
};

export default ProtectedRoute;