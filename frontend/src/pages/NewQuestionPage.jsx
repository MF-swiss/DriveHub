import { useState } from "react";
import { useNavigate } from "react-router";

import { apiFetch } from "../api";
import QuestionForm from "../components/QuestionForm";

const emptyQuestion = {
  category: "",
  text: "",
  answers: ["", "", "", ""],
  correct: "",
  version: 0,
};

function NewQuestionPage() {
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  async function handleSave(question) {
    try {
      const response = await apiFetch("/questions", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(question),
      });

      if (!response.ok) {
        throw new Error(`Status ${response.status}`);
      }
      if (response.status === 401) {
        return;
      }

      navigate("/questions");
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section>
      <h2>Neue Frage</h2>

      {error && (
        <p className="alert alert-error">
          Die Frage konnte nicht gespeichert werden: {error}
        </p>
      )}

      <QuestionForm
        initialQuestion={emptyQuestion}
        onSave={handleSave}
      />
    </section>
  );
}

export default NewQuestionPage;