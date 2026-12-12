export function validateQuestion(question) {
  const { category, text, answers, correct } = question;

  return {
    category: category === "" ? "Wähl eine Kategorie." : "",
    text: text === "" ? "Schreib eine Frage." : "",
    answers: answers.includes("") ? "Füll alle vier Antworten aus." : "",
    correct: answers.includes(correct)
      ? ""
      : "Schreib eine der vier Antworten genau gleich ab.",
  };
}
