import { useState, useEffect } from "react";
import { apiFetch } from "../api";

function ProfilePage() {
  const [profile, setProfile] = useState(null);
  const [games, setGames] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function loadProfile() {
      try {
        const profileResponse = await apiFetch("/users/me");

        if (profileResponse.status === 401) {
          return;
        }

        if (!profileResponse.ok) {
          throw new Error(`Status ${profileResponse.status}`);
        }

        setProfile(await profileResponse.json());

        const gamesResponse = await apiFetch("/games/mine");

        if (!gamesResponse.ok) {
          throw new Error(`Status ${gamesResponse.status}`);
        }

        setGames(await gamesResponse.json());
      } catch (err) {
        setError(err.message);
      }

      setIsLoading(false);
    }

    loadProfile();
  }, []);

  async function handleDelete(id) {
    if (!window.confirm("Dieses Spiel wirklich löschen?")) {
      return;
    }

    try {
      const response = await apiFetch(`/games/${id}`, {
        method: "DELETE",
      });

      if (response.status === 401) {
        return;
      }

      if (!response.ok) {
        throw new Error(`Status ${response.status}`);
      }

      setGames(games.filter((game) => game.id !== id));

      const profileResponse = await apiFetch("/users/me");
      setProfile(await profileResponse.json());

    } catch (err) {
      window.alert(
        `Das Spiel konnte nicht gelöscht werden: ${err.message}`
      );
    }
  }

  if (isLoading) {
    return <p className="loading">Profil wird geladen</p>;
  }

  if (error) {
    return (
      <p className="alert alert-error">
        Das Profil konnte nicht geladen werden: {error}
      </p>
    );
  }

  return (
    <>
      <h2>Mein Profil</h2>

      <p className="muted">
        Angemeldet als {profile.username} mit der Rolle {profile.role}
      </p>

      <div className="stats">
        <div>
          <b>{profile.gamesPlayed}</b>
          <span>Spiele</span>
        </div>

        <div>
          <b>{profile.bestScore}</b>
          <span>Bestes Resultat</span>
        </div>

        <div>
          <b>{profile.totalScore}</b>
          <span>Punkte total</span>
        </div>
      </div>

      <h3>Meine Spiele</h3>

      {games.length === 0 ? (
        <p className="empty">
          Du hast noch kein Spiel gespeichert.
        </p>
      ) : (
        <ul className="list">
          {games.map((game) => (
            <li key={game.id}>
              <span className="badge badge-accent">
                {game.score} von {game.total}
              </span>

              <span className="title">
                {new Date(game.playedAt).toLocaleString("de-CH")}
                <small>Spielrunde {game.id}</small>
              </span>

              <button
                className="btn-danger"
                onClick={() => handleDelete(game.id)}
              >
                Löschen
              </button>
            </li>
          ))}
        </ul>
      )}
    </>
  );
}

export default ProfilePage;