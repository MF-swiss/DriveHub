import { Link } from "react-router";

function ForbiddenPage() {
  return (
    <section>
      <h2>Kein Zugriff</h2>

      <p className="muted">
        Diese Seite ist nicht für deine Rolle.
        Neu anmelden ändert daran nichts.
      </p>

      <Link
        className="btn btn-primary"
        to="/questions"
      >
        Zur Fragenliste
      </Link>
    </section>
  );
}

export default ForbiddenPage;