// src/Login.js
import React from "react";
import axios from "axios";
import { GoogleOAuthProvider, GoogleLogin } from "@react-oauth/google";

const CLIENT_ID = "502975862898-lqhsroq6a9edc4cl9s4e6s2dei0gf6cq.apps.googleusercontent.com"; // <-- your client id

function LoginCard() {
  const onSuccess = async (credentialResponse) => {
    try {
      // credentialResponse.credential contains the id_token
      const idToken = credentialResponse.credential;
      // send to backend to verify + exchange for your app JWT
      const resp = await axios.post("http://localhost:8082/auth/google", {
        idToken
      }, { withCredentials: false });
      // backend should return { token: "app-jwt", ...student }
      console.log("backend response", resp.data);
      // save token and navigate
      localStorage.setItem("app_jwt", resp.data.token);
      alert("Login successful");
    } catch (err) {
      console.error("Login -> backend error:", err.response || err.message || err);
      alert("Login failed. Check console for details.");
    }
  };

  const onError = () => {
    console.error("Google login failed (client-side).");
    alert("Google sign-in failed in browser. See console.");
  };

  return (
    <GoogleOAuthProvider clientId={CLIENT_ID}>
      <div style={{display:"flex",minHeight:"100vh",alignItems:"center",justifyContent:"center"}}>
        <div style={{width:500,padding:32,boxShadow:"0 4px 30px rgba(0,0,0,0.08)",borderRadius:10}}>
          <h2>Academic ERP - Student Login</h2>
          <p>Login with your Google account</p>
          <GoogleLogin
            onSuccess={onSuccess}
            onError={onError}
            useOneTap={false}
            text="signin_with"
          />
        </div>
      </div>
    </GoogleOAuthProvider>
  );
}

export default LoginCard;
