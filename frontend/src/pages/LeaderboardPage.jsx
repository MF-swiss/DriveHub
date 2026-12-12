import { useEffect, useState } from "react";
import { apiFetch } from "../api";

function LeaderboardPage() {
  const [drivers, setDrivers] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    apiFetch("/trips/leaderboard")
      .then(async (response) => {
        if (!response.ok) {
          const body = await response.json().catch(() => ({}));
          throw new Error(body.message || `Status ${response.status}`);
        }
        setDrivers(await response.json());
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  return (
    <section>
      <h1>Fahrer-Rangliste</h1>
      <p className="muted">Sortiert nach insgesamt gefahrenen Kilometern.</p>
      {error && <p className="alert alert-error">{error}</p>}
      {loading ? <p className="loading">Rangliste wird geladen …</p> : drivers.length === 0 ? (
        <p className="empty">Die Rangliste erscheint nach den ersten Fahrten.</p>
      ) : (
        <div className="table-scroll">
          <table>
            <thead>
              <tr><th>Rang</th><th>Fahrer</th><th>Abgeschlossene Fahrten</th><th>Gefahrene Kilometer</th></tr>
            </thead>
            <tbody>
              {drivers.map((driver, index) => (
                <tr key={driver.username}>
                  <td className="rank">{index + 1}</td>
                  <td>{driver.username}</td>
                  <td className="number">{driver.completedTrips}</td>
                  <td className="number">{driver.totalKilometers.toLocaleString("de-CH")} km</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}

export default LeaderboardPage;
