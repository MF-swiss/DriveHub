import { Link } from "react-router";
import { useAuth } from "../auth/useAuth";

function StartPage() {
  const { auth } = useAuth();

  return (
    <section>
      <p className="badge badge-accent">Fahrzeugverwaltung</p>
      <h1>Willkommen bei DriveHub</h1>
      <p className="muted">
        Fahrzeuge buchen, Fahrten protokollieren und Kilometerstände zentral
        verwalten.
      </p>
      {auth ? (
        <div className="row">
          <Link className="btn btn-primary" to="/vehicles">Fahrzeuge ansehen</Link>
          <Link className="btn" to="/bookings">Fahrt buchen</Link>
        </div>
      ) : (
        <Link className="btn btn-primary" to="/login">Anmelden</Link>
      )}
    </section>
  );
}

export default StartPage;
