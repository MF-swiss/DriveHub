import { NavLink } from "react-router";
import { useAuth } from "../auth/useAuth";

function Navigation() {
  const { auth, logout } = useAuth();

  return (
    <nav>
      {auth ? (
        <>
          <NavLink to="/">Übersicht</NavLink>
          <NavLink to="/vehicles">Fahrzeuge</NavLink>
          <NavLink to="/bookings">Buchungen</NavLink>
          <NavLink to="/history">Fahrten</NavLink>
          <NavLink to="/leaderboard">
            Fahrer-Rangliste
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
          <NavLink to="/">Start</NavLink>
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