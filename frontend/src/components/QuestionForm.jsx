import { useState } from "react";
import { validateQuestion } from "../validateQuestion";

const categories = ["Technik", "Sport", "Geografie"];
const letters = ["A", "B", "C", "D"];

function QuestionForm({ initialQuestion, onSave }) {
  const [category, setCategory] = useState(initialQuestion.category);
  const [text, setText] = useState(initialQuestion.text);
  const [answers, setAnswers] = useState(initialQuestion.answers);
  const [correct, setCorrect] = useState(initialQuestion.correct);
  const [errors, setErrors] = useState({});

  function handleSubmit(e) {
    e.preventDefault();

    const newErrors = validateQuestion({ category, text, answers, correct });
    setErrors(newErrors);

    if (
      newErrors.category ||
      newErrors.text ||
      newErrors.answers ||
      newErrors.correct
    ) {
      return;
    }

    onSave({
      category,
      text,
      answers,
      correct,
      version: initialQuestion.version,
    });
  }

  return (
    <form onSubmit={handleSubmit}>
      <div className={errors.category ? "field invalid" : "field"}>
        <label htmlFor="category">Kategorie</label>
        <select
          id="category"
          value={category}
          onChange={(e) => setCategory(e.target.value)}
        >
          <option value="">Bitte wählen</option>
          {categories.map((name) => (
            <option key={name}>{name}</option>
          ))}
        </select>
        {errors.category && <span className="error">{errors.category}</span>}
      </div>

      <div className={errors.text ? "field invalid" : "field"}>
        <label htmlFor="text">Frage</label>
        <input
          id="text"
          value={text}
          onChange={(e) => setText(e.target.value)}
        />
        {errors.text && <span className="error">{errors.text}</span>}
      </div>

      <fieldset>
        <legend>Antworten</legend>
        {letters.map((letter, index) => (
          <div
            key={letter}
            className={
              errors.answers && answers[index] === "" ? "field invalid" : "field"
            }
          >
            <input
              placeholder={`Antwort ${letter}`}
              value={answers[index]}
              onChange={(e) => setAnswers(answers.with(index, e.target.value))}
            />
          </div>
        ))}
        {errors.answers && <span className="error">{errors.answers}</span>}
      </fieldset>

      <div className={errors.correct ? "field invalid" : "field"}>
        <label htmlFor="correct">Richtige Antwort</label>
        <input
          id="correct"
          value={correct}
          onChange={(e) => setCorrect(e.target.value)}
        />
        {errors.correct && <span className="error">{errors.correct}</span>}
      </div>

      <div className="row row-end">
        <button type="submit" className="btn-primary">
          Speichern
        </button>
      </div>
    </form>
  );
}

export default QuestionForm;
