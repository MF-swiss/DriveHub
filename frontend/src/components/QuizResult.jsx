function QuizResult({ score, total, onRestart }) {
  return (
    <section>
      <h2>Dein Resultat</h2>

      <div className="stats">
        <div>
          <b>{score} / {total}</b>
          <span>Richtige Antworten</span>
        </div>
        <div>
          <b>{total - score}</b>
          <span>Falsche Antworten</span>
        </div>
      </div>

      <button className="btn-primary" onClick={onRestart}>
        Neues Spiel
      </button>
    </section>
  );
}

export default QuizResult;
