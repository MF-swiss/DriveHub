import { useState, useEffect } from "react";
import { Link } from "react-router";

import { API_URL, apiFetch } from "../api";
import { useAuth } from "../auth/useAuth";

function QuestionsPage() {
  const [questions, setQuestions] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  const { auth } = useAuth();
  const isAdmin = auth?.role === "ADMIN";

  useEffect(() => {
    async function loadQuestions() {
      try {
        const response = await fetch(`${API_URL}/questions`);

        if (!response.ok) {
          throw new Error(`Status ${response.status}`);
        }

        const data = await response.json();
        setQuestions(data);
      } catch (err) {
        setError(err.message);
      }

      setIsLoading(false);
    }

    loadQuestions();
  }, []);

  async function handleDelete(id) {
    if (!window.confirm("Diese Frage wirklich löschen?")) {
      return;
    }

    try {
      const response = await apiFetch(`/questions/${id}`, {
        method: "DELETE",
      });

      if (response.status === 409) {
        const body = await response.json();
        throw new Error(body.message);
      }
      
      if (!response.ok) {
        throw new Error(`Status ${response.status}`);
      }

      setQuestions(
        questions.filter((question) => question.id !== id)
      );
    } catch (err) {
      window.alert(
        `Die Frage konnte nicht gelöscht werden: ${err.message}`
      );
    }
  }

  if (isLoading) {
    return (
      <p className="loading">
        Fragen werden geladen
      </p>
    );
  }

  if (error) {
    return (
      <p className="alert alert-error">
        Die Fragen konnten nicht geladen werden: {error}
      </p>
    );
  }

  return (
    <>
      <h2>Fragenliste</h2>

      <p className="muted">
        {questions.length} Fragen
      </p>

      <ul className="list">
        {questions.map((question) => (
          <li key={question.id}>
            <span className="badge badge-accent">
              {question.category}
            </span>

            <span className="title">
              {question.text}
              <small>
                Richtig ist {question.correct}
              </small>
            </span>

            {isAdmin && (
              <>
                <Link
                  className="btn"
                  to={`/questions/${question.id}/edit`}
                >
                  Bearbeiten
                </Link>

                <button
                  className="btn-danger"
                  onClick={() =>
                    handleDelete(question.id)
                  }
                >
                  Löschen
                </button>
              </>
            )}
          </li>
        ))}
      </ul>
    </>
  );
}

export default QuestionsPage;