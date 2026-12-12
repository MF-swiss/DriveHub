import { useState, useEffect } from "react";
import { useNavigate } from "react-router";

import { AuthContext } from "./AuthContext";
import { setUnauthorizedHandler } from "../api";

function loadAuth() {
  const saved = sessionStorage.getItem("auth");
  return saved ? JSON.parse(saved) : null;
}

function AuthProvider({ children }) {
  const [auth, setAuth] = useState(loadAuth);
  const [message, setMessage] = useState(null);

  const navigate = useNavigate();

  function login(loginResponse) {
    sessionStorage.setItem(
      "auth",
      JSON.stringify(loginResponse)
    );

    setAuth(loginResponse);
    setMessage(null);
  }

  function logout() {
    sessionStorage.removeItem("auth");
    setAuth(null);
  }

  useEffect(() => {
    setUnauthorizedHandler(() => {
      sessionStorage.removeItem("auth");
      setAuth(null);
      setMessage("Deine Anmeldung ist abgelaufen.");
      navigate("/login");
    });
  }, [navigate]);

  return (
    <AuthContext.Provider
      value={{
        auth,
        message,
        login,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export default AuthProvider;