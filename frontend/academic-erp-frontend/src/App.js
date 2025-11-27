import React, { useState, useEffect } from "react";
import LoginPage from "./pages/LoginPage";
import Dashboard from "./pages/Dashboard";
import { getStoredToken, logout } from "./auth";

function App() {
  const [token, setToken] = useState(getStoredToken());
  const [studentId, setStudentId] = useState(localStorage.getItem("studentId"));

  useEffect(() => {
    setToken(getStoredToken());
    setStudentId(localStorage.getItem("studentId"));
  }, []);

  function onLoginSuccess(data) {
    // data = { token: "<appJwt>", studentId: 1 }
    localStorage.setItem("appJwt", data.token);
    localStorage.setItem("studentId", data.studentId);
    setToken(data.token);
    setStudentId(String(data.studentId));
  }

  function onLogout() {
    logout();
    setToken(null);
    setStudentId(null);
  }

  if (!token || !studentId) {
    return <LoginPage onLoginSuccess={onLoginSuccess} />;
  }

  return <Dashboard jwt={token} studentId={studentId} onLogout={onLogout} />;
}

export default App;
