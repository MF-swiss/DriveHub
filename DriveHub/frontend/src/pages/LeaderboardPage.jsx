import { useEffect, useState } from "react";

import { apiFetch } from "../api";

function LeaderboardPage() {
  const [entries, setEntries] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function loadLeaderboard() {
      try {
        const response = await apiFetch("/leaderboard");

        if (!response.ok) {
          throw new Error(`Status ${response.status}`);
        }

        setEntries(await response.json());
      } catch (err) {
        setError(err.message);
      }

      setIsLoading(false);
    }

    loadLeaderboard();
  }, []);

  if (isLoading) {
    return <p className="loading">Rangliste wird geladen</p>;
  }

  if (error) {
    return (
      <p className="alert alert-error">
        Die Rangliste konnte nicht geladen werden: {error}
      </p>
    );
  }

  return (
    <>
      <h2>Rangliste</h2>

      {entries.length === 0 ? (
        <p className="empty">Noch keine Spiele vorhanden.</p>
      ) : (
        <ol className="list">
          {entries.map((entry, index) => (
            <li key={entry.username}>
              <span className="rank">{index + 1}</span>

              <span className="title">
                {entry.username}
                <small>{entry.gamesPlayed} Spiele</small>
              </span>

              <span className="badge badge-accent">
                {entry.bestScore} Punkte
              </span>
            </li>
          ))}
        </ol>
      )}
    </>
  );
}

export default LeaderboardPage;