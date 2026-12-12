import { Link } from "react-router";

function StartPage() {
  return (
    <section>
      <h1>Teste dein Wissen</h1>
      <p className="muted">
        Eine Frage nach der anderen. Am Schluss siehst du, wie viele du richtig
        hast.
      </p>
      <Link className="btn btn-primary" to="/quiz">
        Quiz starten
      </Link>
    </section>
  );
}

export default StartPage;
