import { Link } from "react-router";

function NotFoundPage() {
  return (
    <section>
      <h2>Seite nicht gefunden</h2>
      <p className="muted">Diese Adresse gibt es in der App nicht.</p>
      <Link className="btn btn-primary" to="/">
        Zur Startseite
      </Link>
    </section>
  );
}

export default NotFoundPage;
