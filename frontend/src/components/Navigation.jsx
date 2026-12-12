import { NavLink } from "react-router";
import { useAuth } from "../auth/useAuth";

function Navigation() {
  const { auth, logout } = useAuth();

  const isAdmin = auth?.role === "ADMIN";

  return (
    <nav>
      <NavLink to="/">Start</NavLink>
      <NavLink to="/quiz">Quiz</NavLink>
      <NavLink to="/questions">Fragen</NavLink>

      {isAdmin && (
        <NavLink to="/questions/new">
          Neue Frage
        </NavLink>
      )}

      {auth ? (
        <>
          <NavLink to="/leaderboard">
            Rangliste
          </NavLink>

          <NavLink to="/profile">
            Mein Profil
          </NavLink>

          <span className="muted">
            {auth.username}
          </span>

          <button
            className="btn-ghost"
            onClick={logout}
          >
            Abmelden
          </button>
        </>
      ) : (
        <>
          <NavLink to="/login">
            Login
          </NavLink>

          <NavLink to="/register">
            Registrieren
          </NavLink>
        </>
      )}
    </nav>
  );
}

export default Navigation;