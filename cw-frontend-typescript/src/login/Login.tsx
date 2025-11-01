import React, { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import axios from "axios";
import { API_ENDPOINT } from "../config";

const Login = () => {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const navigate = useNavigate();

  const handleLogin = async () => {
    try {
      const response = await axios.get(API_ENDPOINT+"/account/login", {
        params: { username, password },
      });
      const account = response.data;

      sessionStorage.setItem("auth", "true");
      sessionStorage.setItem("accountType", account.accountType);
      sessionStorage.setItem("accountInfo", JSON.stringify(account));

      if (account.accountType === "ADMIN") {
        sessionStorage.setItem("adminId", account.id); // Save adminId
        navigate("/admin");
      } else if (account.accountType === "STUDENT") {
        sessionStorage.setItem("studentId", account.id); // Save studentId
        navigate("/student");
      } else if (account.accountType === "PROFESSOR") {
        sessionStorage.setItem("professorId", account.id); // Save professorId
        navigate("/professor");
      } else {
        navigate("/");
      }
    } catch (error) {
      alert("Invalid credentials");
    }
  };

  return (
      <div className="login-container"> {/* Center the card */}
        <div className="login-card"> {/* Styled card */}
          <h2>Login</h2> {/* Styled heading */}
          <div className="form-group"> {/* Styled input group */}
            <input
                type="text"
                placeholder="Username"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
            />
          </div>
          <div className="form-group"> {/* Styled input group */}
            <input
                type="password"
                placeholder="Password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
            />
          </div>
          <button className="login-button" onClick={handleLogin}> {/* Styled button */}
            Login
          </button>
          <p className="register-link"> {/* Styled paragraph */}
            Don't have an account?{" "}
            <Link to="/register" className="register-button">
              Register here
            </Link>
          </p>
        </div>
      </div>
  );
};

export default Login;