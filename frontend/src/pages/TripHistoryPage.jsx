import { useEffect, useState } from "react";
import { apiFetch } from "../api";

function TripHistoryPage() {
  const [trips, setTrips] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    apiFetch("/trips/mine")
      .then(async (response) => {
        if (!response.ok) {
          const body = await response.json().catch(() => ({}));
          throw new Error(body.message || `Status ${response.status}`);
        }
        setTrips(await response.json());
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  return (
    <section>
      <h1>Meine Fahrten</h1>
      <p className="muted">Deine persönliche Fahrtenhistorie.</p>
      {error && <p className="alert alert-error">{error}</p>}
      {loading ? <p className="loading">Fahrten werden geladen …</p> : trips.length === 0 ? (
        <p className="empty">Noch keine abgeschlossenen Fahrten.</p>
      ) : (
        <div className="table-scroll">
          <table>
            <thead>
              <tr><th>Abgeschlossen</th><th>Fahrzeug</th><th>Kontrollschild</th><th>Start</th><th>Ende</th><th>Distanz</th></tr>
            </thead>
            <tbody>
              {trips.map((trip) => (
                <tr key={trip.id}>
                  <td>{new Date(trip.recordedAt).toLocaleString("de-CH")}</td>
                  <td>{trip.make} {trip.model}</td>
                  <td>{trip.licensePlate}</td>
                  <td>{trip.startMileage.toLocaleString("de-CH")} km</td>
                  <td>{trip.endMileage.toLocaleString("de-CH")} km</td>
                  <td className="number">{trip.distanceKm.toLocaleString("de-CH")} km</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}

export default TripHistoryPage;
