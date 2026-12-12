import { Navigate, Outlet } from "react-router";
import { useAuth } from "../auth/useAuth";

function RequireLogin() {
  const { auth } = useAuth();

  if (!auth) {
    return <Navigate to="/login" replace />;
  }

  return <Outlet />;
}

export default RequireLogin;