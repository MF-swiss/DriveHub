import { Outlet } from "react-router";

import { useAuth } from "../auth/useAuth";
import ForbiddenPage from "../pages/ForbiddenPage";

function RequireRole({ role }) {
  const { auth } = useAuth();

  if (auth.role !== role) {
    return <ForbiddenPage />;
  }

  return <Outlet />;
}

export default RequireRole;