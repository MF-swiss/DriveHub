import { useState } from "react";

const letters = ["A", "B", "C", "D"];

function QuestionCard({ question, number, total, onAnswer, onNext }) {
  const { category, text, answers, correct } = question;
  const [selected, setSelected] = useState(null);

  const isAnswered = selected !== null;
  const isCorrect = selected === correct;

  function handleClick(answer) {
    setSelected(answer);
    onAnswer(answer);
  }

  function classFor(answer) {
    if (!isAnswered) return "";
    if (answer === correct) return "correct";
    if (answer === selected) return "wrong";
    return "";
  }

  return (
    <section>
      <div className="card-head">
        <span className="badge badge-accent">{category}</span>
        <span className="score">Frage <b>{number}</b> von {total}</span>
      </div>

      <p className="question">{text}</p>

      <div className="answers">
        {answers.map((answer, index) => (
          <button
            key={answer}
            data-letter={letters[index]}
            className={classFor(answer)}
            disabled={isAnswered}
            onClick={() => handleClick(answer)}
          >
            {answer}
          </button>
        ))}
      </div>

      {isAnswered && (
        <p className={isCorrect ? "alert alert-success" : "alert alert-error"}>
          {isCorrect ? "Richtig!" : `Leider falsch. Richtig ist ${correct}.`}
        </p>
      )}

      {isAnswered && (
        <div className="row row-end">
          <button className="btn-primary" onClick={onNext}>
            Weiter
          </button>
        </div>
      )}
    </section>
  );
}

export default QuestionCard;
