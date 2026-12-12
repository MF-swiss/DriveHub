import { useCallback, useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router";

import { apiFetch } from "../api";
import QuestionForm from "../components/QuestionForm";

function EditQuestionPage() {
  const { id } = useParams();

  const [question, setQuestion] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);
  const [conflict, setConflict] = useState(null);

  const navigate = useNavigate();

  const loadQuestion = useCallback(async () => {
    try {
      const response = await apiFetch(`/questions/${id}`);

      if (!response.ok) {
        throw new Error(`Status ${response.status}`);
      }

      const data = await response.json();
      setQuestion(data);
      setConflict(null);
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  }, [id]);

  useEffect(() => {
    async function loadInitialQuestion() {
      try {
        const response = await apiFetch(`/questions/${id}`);

        if (!response.ok) {
          throw new Error(`Status ${response.status}`);
        }

        const data = await response.json();
        setQuestion(data);
      } catch (err) {
        setError(err.message);
      } finally {
        setIsLoading(false);
      }
    }

    loadInitialQuestion();
  }, [id]);

  async function reloadQuestion() {
    setIsLoading(true);
    setError(null);
    await loadQuestion();
  }

  async function handleSave(updatedQuestion) {
    try {
      const response = await apiFetch(
        `/questions/${id}`,
        {
          method: "PUT",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify(updatedQuestion),
        }
      );

      if (response.status === 401) {
        return;
      }

      if (response.status === 409) {
        const body = await response.json();
        setConflict(
          body.message ||
          "Die Frage wurde inzwischen geändert."
        );
        return;
      }

      if (!response.ok) {
        throw new Error(`Status ${response.status}`);
      }

      navigate("/questions");
    } catch (err) {
      setConflict(
        `Die Frage konnte nicht gespeichert werden: ${err.message}`
      );
    }
  }

  if (isLoading) {
    return (
      <p className="loading">
        Frage wird geladen
      </p>
    );
  }

  if (error) {
    return (
      <p className="alert alert-error">
        Die Frage konnte nicht geladen werden: {error}
      </p>
    );
  }

  return (
    <section>
      <h2>Frage bearbeiten</h2>

      {conflict && (
        <div className="alert alert-error">
          <p>{conflict}</p>
          <button
            type="button"
            className="btn-ghost"
            onClick={reloadQuestion}
          >
            Neu laden
          </button>
        </div>
      )}

      <QuestionForm
        key={`${question.id}-${question.version}`}
        initialQuestion={question}
        onSave={handleSave}
      />
    </section>
  );
}

export default EditQuestionPage;