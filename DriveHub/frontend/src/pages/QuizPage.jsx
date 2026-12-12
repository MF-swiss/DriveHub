import { useState, useEffect } from "react";
import { API_URL, apiFetch } from "../api";
import { useAuth } from "../auth/useAuth";
import QuestionCard from "../components/QuestionCard";
import QuizResult from "../components/QuizResult";

function QuizPage() {
  const [questions, setQuestions] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);
  const [score, setScore] = useState(0);
  const [index, setIndex] = useState(0);
  const [answers, setAnswers] = useState([]);
  const [savedGame, setSavedGame] = useState(null);
  const [saveError, setSaveError] = useState(null);

  const { auth } = useAuth();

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

  const question = questions[index];
  const isFinished = index === questions.length;

  function handleAnswer(chosen) {
    if (chosen === question.correct) {
      setScore(score + 1);
    }

    setAnswers([
      ...answers,
      {
        questionId: question.id,
        chosen: chosen,
      },
    ]);
  }

  async function saveGame() {
    try {
      const response = await apiFetch("/games", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          answers: answers,
        }),
      });

      if (response.status === 401) {
        return;
      }

      if (!response.ok) {
        throw new Error(`Status ${response.status}`);
      }

      const game = await response.json();

      setSavedGame(game);
    } catch (err) {
      setSaveError(err.message);
    }
  }


  function handleNext() {
    const next = index + 1;

    setIndex(next);

    if (next === questions.length && auth) {
      saveGame();
    }
  }

  function handleRestart() {
    setIndex(0);
    setScore(0);
    setAnswers([]);
    setSavedGame(null);
    setSaveError(null);
  }

  if (isLoading) {
    return <p className="loading">Fragen werden geladen</p>;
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
      <p className="score">Punkte <b>{score}</b> von {questions.length}</p>

      {isFinished ? (
        <>
          {savedGame && (
            <p className="alert alert-success">
              Gespeichert: {savedGame.score} von {savedGame.total} Punkten,
              gerechnet vom Server.
            </p>
          )}

          {saveError && (
            <p className="alert alert-error">
              Das Spiel konnte nicht gespeichert werden:
              {saveError}
            </p>
          )}

          {!auth && (
            <p className="alert alert-warning">
              Nicht gespeichert. Dein Resultat zählt erst,
              wenn du angemeldet bist.
            </p>
          )}

          <QuizResult
            score={score}
            total={questions.length}
            onRestart={handleRestart}
          />
        </>
      ) : (
        <QuestionCard
          key={question.id}
          question={question}
          number={index + 1}
          total={questions.length}
          onAnswer={handleAnswer}
          onNext={handleNext}
        />
      )}
    </>
  );
}

export default QuizPage;
