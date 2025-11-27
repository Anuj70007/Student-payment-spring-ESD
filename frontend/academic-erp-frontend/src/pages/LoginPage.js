import React from "react";
import { GoogleLogin } from "@react-oauth/google";
import { exchangeGoogleToken } from "../api";

/*
Login flow:
- GoogleLogin returns a credential (id_token).
- We POST that to backend /auth/google (body { idToken }) to get app JWT and studentId.
*/

export default function LoginPage({ onLoginSuccess }) {
  const handleSuccess = async (credentialResponse) => {
    try {
      const idToken = credentialResponse.credential;
      if (!idToken) throw new Error("No credential returned by Google");
      const data = await exchangeGoogleToken(idToken);
      // data should include { token, studentId }
      onLoginSuccess(data);
    } catch (err) {
      console.error("Login failed", err);
      alert("Login failed. Check console for details.");
    }
  };

  const handleError = () => {
    console.error("Google login error");
    alert("Google login failed");
  };

  return (
    <div className="login-page">
      <div className="card">
        <h1>Academic ERP - Student Login</h1>
        <p>Login with your Google account</p>

        <GoogleLogin onSuccess={handleSuccess} onError={handleError} />

        <p className="hint">
          Use your institute Google account. On success the backend will create/verify
          the student and return an application JWT.
        </p>
      </div>
    </div>
  );
}
