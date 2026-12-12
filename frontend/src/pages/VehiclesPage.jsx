import { useCallback, useEffect, useState } from "react";
import { apiFetch } from "../api";
import { useAuth } from "../auth/useAuth";

const emptyForm = { make: "", model: "", licensePlate: "", mileage: "" };

async function responseMessage(response) {
  const body = await response.json().catch(() => ({}));
  return body.message || `Anfrage fehlgeschlagen (Status ${response.status}).`;
}

function VehiclesPage() {
  const { auth } = useAuth();
  const isAdmin = auth?.role === "ADMIN";
  const [cars, setCars] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editing, setEditing] = useState(null);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [loading, setLoading] = useState(true);

  const loadCars = useCallback(async () => {
    const response = await apiFetch(isAdmin ? "/cars/manage" : "/cars");
    if (!response.ok) throw new Error(await responseMessage(response));
    const data = await response.json();
    setCars(data);
    setLoading(false);
    return data;
  }, [isAdmin]);

  useEffect(() => {
    let cancelled = false;
    apiFetch(isAdmin ? "/cars/manage" : "/cars")
      .then(async (response) => {
        if (!response.ok) throw new Error(await responseMessage(response));
        return response.json();
      })
      .then((data) => {
        if (!cancelled) setCars(data);
      })
      .catch((err) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => { cancelled = true; };
  }, [isAdmin]);

  function startEditing(car) {
    setEditing(car);
    setForm({
      make: car.make,
      model: car.model,
      licensePlate: car.licensePlate,
      mileage: String(car.mileage),
    });
    setError("");
    setNotice("");
  }

  function resetForm() {
    setEditing(null);
    setForm(emptyForm);
    setError("");
  }

  async function saveCar(event) {
    event.preventDefault();
    setError("");
    setNotice("");

    const payload = {
      ...form,
      mileage: Number(form.mileage),
    };
    if (editing) payload.version = editing.version;

    try {
      const response = await apiFetch(
        editing ? `/cars/${editing.id}` : "/cars",
        {
          method: editing ? "PUT" : "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload),
        }
      );
      if (!response.ok) throw new Error(await responseMessage(response));
      resetForm();
      setNotice(editing ? "Fahrzeug aktualisiert." : "Fahrzeug erfasst.");
      await loadCars();
    } catch (err) {
      setError(err.message);
      if (err.message.includes("inzwischen")) {
        try {
          const currentCars = await loadCars();
          const currentCar = currentCars.find((car) => car.id === editing?.id);
          if (currentCar) setEditing(currentCar);
        } catch (loadError) {
          setError(loadError.message);
        }
      }
    }
  }

  async function deactivateCar(car) {
    if (!window.confirm(`${car.make} ${car.model} (${car.licensePlate}) deaktivieren?`)) return;
    setError("");
    setNotice("");
    try {
      const response = await apiFetch(`/cars/${car.id}`, { method: "DELETE" });
      if (!response.ok) throw new Error(await responseMessage(response));
      setNotice("Fahrzeug deaktiviert.");
      await loadCars();
    } catch (err) {
      setError(err.message);
    }
  }

  async function activateCar(car) {
    setError("");
    setNotice("");
    try {
      const response = await apiFetch(`/cars/${car.id}/activate`, { method: "POST" });
      if (!response.ok) throw new Error(await responseMessage(response));
      setNotice("Fahrzeug wieder aktiviert.");
      await loadCars();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <>
      <section>
        <h1>Fahrzeuge</h1>
        <p className="muted">
          Aktuelle Flottenfahrzeuge und Kilometerstände. Nur Admins können
          Fahrzeuge erfassen, ändern oder deaktivieren.
        </p>
        {error && <p className="alert alert-error">{error}</p>}
        {notice && <p className="alert alert-success">{notice}</p>}
        {loading ? (
          <p className="loading">Fahrzeuge werden geladen …</p>
        ) : cars.length === 0 ? (
          <p className="empty">Noch keine Fahrzeuge vorhanden.</p>
        ) : (
          <div className="vehicle-grid">
            {cars.map((car) => (
              <article className="vehicle-card" key={car.id}>
                <div className="row">
                  <h2>{car.make} {car.model}</h2>
                  {!car.active && <span className="badge badge-danger">Deaktiviert</span>}
                </div>
                <p className="muted">{car.licensePlate}</p>
                <p className="vehicle-mileage">{car.mileage.toLocaleString("de-CH")} km</p>
                {isAdmin && car.active && (
                  <div className="row">
                    <button type="button" onClick={() => startEditing(car)}>Bearbeiten</button>
                    <button type="button" className="btn-danger" onClick={() => deactivateCar(car)}>
                      Deaktivieren
                    </button>
                  </div>
                )}
                {isAdmin && !car.active && (
                  <button type="button" onClick={() => activateCar(car)}>Aktivieren</button>
                )}
              </article>
            ))}
          </div>
        )}
      </section>

      {isAdmin && (
        <section>
          <h2>{editing ? "Fahrzeug bearbeiten" : "Fahrzeug erfassen"}</h2>
          <form onSubmit={saveCar}>
            <div className="form-grid">
              <div className="field">
                <label htmlFor="make">Marke</label>
                <input id="make" required value={form.make}
                  onChange={(event) => setForm({ ...form, make: event.target.value })} />
              </div>
              <div className="field">
                <label htmlFor="model">Modell</label>
                <input id="model" required value={form.model}
                  onChange={(event) => setForm({ ...form, model: event.target.value })} />
              </div>
              <div className="field">
                <label htmlFor="plate">Kontrollschild</label>
                <input id="plate" required value={form.licensePlate}
                  onChange={(event) => setForm({ ...form, licensePlate: event.target.value })} />
              </div>
              <div className="field">
                <label htmlFor="mileage">Kilometerstand</label>
                <input id="mileage" type="number" min="0" required value={form.mileage}
                  onChange={(event) => setForm({ ...form, mileage: event.target.value })} />
              </div>
            </div>
            <div className="row row-end">
              {editing && <button type="button" className="btn-ghost" onClick={resetForm}>Abbrechen</button>}
              <button type="submit" className="btn-primary">
                {editing ? "Änderungen speichern" : "Fahrzeug erfassen"}
              </button>
            </div>
          </form>
        </section>
      )}
    </>
  );
}

export default VehiclesPage;
