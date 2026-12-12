import { useCallback, useEffect, useState } from "react";
import { apiFetch } from "../api";
import { useAuth } from "../auth/useAuth";

function localDateTime(hoursFromNow) {
  const date = new Date(Date.now() + hoursFromNow * 60 * 60 * 1000);
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 16);
}

async function responseMessage(response) {
  const body = await response.json().catch(() => ({}));
  return body.message || `Anfrage fehlgeschlagen (Status ${response.status}).`;
}

function BookingsPage() {
  const [cars, setCars] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [carId, setCarId] = useState("");
  const [scheduledStart, setScheduledStart] = useState(() => localDateTime(1));
  const [scheduledEnd, setScheduledEnd] = useState(() => localDateTime(2));
  const [finishing, setFinishing] = useState(null);
  const [startMileage, setStartMileage] = useState("");
  const [endMileage, setEndMileage] = useState("");
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [loading, setLoading] = useState(true);
  const { auth } = useAuth();
  const isAdmin = auth?.role === "ADMIN";
  const [allBookings, setAllBookings] = useState([]);

  const loadAllBookings = useCallback(async () => {
    if (!isAdmin) return null;
    const response = await apiFetch("/bookings/all");
    if (!response.ok) throw new Error(await responseMessage(response));
    return response.json();
  }, [isAdmin]);

  useEffect(() => {
    let cancelled = false;
    loadAllBookings()
      .then((loadedBookings) => {
        if (!cancelled && loadedBookings) setAllBookings(loadedBookings);
      })
      .catch((err) => {
        if (!cancelled) setError(err.message);
      });
    return () => { cancelled = true; };
  }, [loadAllBookings]);

  const loadData = useCallback(async () => {
    const [carsResponse, bookingsResponse] = await Promise.all([
      apiFetch("/cars"),
      apiFetch("/bookings/mine"),
    ]);
    if (!carsResponse.ok) throw new Error(await responseMessage(carsResponse));
    if (!bookingsResponse.ok) throw new Error(await responseMessage(bookingsResponse));
    const availableCars = await carsResponse.json();
    setCars(availableCars);
    setBookings(await bookingsResponse.json());
    setCarId((current) => current || String(availableCars[0]?.id || ""));
    setLoading(false);
    const loadedBookings = await loadAllBookings();
    if (loadedBookings) setAllBookings(loadedBookings);
  }, [loadAllBookings]);

  useEffect(() => {
    let cancelled = false;
    Promise.all([apiFetch("/cars"), apiFetch("/bookings/mine")])
      .then(async ([carsResponse, bookingsResponse]) => {
        if (!carsResponse.ok) throw new Error(await responseMessage(carsResponse));
        if (!bookingsResponse.ok) throw new Error(await responseMessage(bookingsResponse));
        return [await carsResponse.json(), await bookingsResponse.json()];
      })
      .then(([availableCars, myBookings]) => {
        if (cancelled) return;
        setCars(availableCars);
        setBookings(myBookings);
        setCarId((current) => current || String(availableCars[0]?.id || ""));
      })
      .catch((err) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => { cancelled = true; };
  }, []);

  async function createBooking(event) {
    event.preventDefault();
    setError("");
    setNotice("");
    try {
      const response = await apiFetch("/bookings", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          carId: Number(carId),
          scheduledStart,
          scheduledEnd,
        }),
      });
      if (!response.ok) throw new Error(await responseMessage(response));
      setNotice("Fahrzeug wurde gebucht.");
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  function beginTrip(booking) {
    setFinishing(booking);
    setStartMileage(String(booking.car.mileage));
    setEndMileage(String(booking.car.mileage));
    setError("");
    setNotice("");
  }

  async function completeTrip(event) {
    event.preventDefault();
    setError("");
    setNotice("");
    try {
      const response = await apiFetch(`/bookings/${finishing.id}/complete`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          startMileage: Number(startMileage),
          endMileage: Number(endMileage),
        }),
      });
      if (!response.ok) throw new Error(await responseMessage(response));
      setFinishing(null);
      setNotice("Fahrt abgeschlossen. Fahrtenhistorie und Kilometerstand wurden aktualisiert.");
      await loadData();
    } catch (err) {
      setError(err.message);
      if (err.message.includes("aktualisieren")) {
        await loadData().catch((loadError) => setError(loadError.message));
      }
    }
  }

  async function cancelBooking(booking) {
    setError("");
    setNotice("");
    try {
      const response = await apiFetch(`/bookings/${booking.id}/cancel`, { method: "POST" });
      if (!response.ok) throw new Error(await responseMessage(response));
      setNotice("Buchung wurde storniert.");
      await loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <>
      <section>
        <h1>Fahrzeug buchen</h1>
        <p className="muted">Wähle ein verfügbares Fahrzeug und den geplanten Zeitraum.</p>
        {error && <p className="alert alert-error">{error}</p>}
        {notice && <p className="alert alert-success">{notice}</p>}
        {cars.length === 0 ? (
          <p className="empty">Zurzeit sind keine Fahrzeuge verfügbar.</p>
        ) : (
          <form onSubmit={createBooking}>
            <div className="form-grid">
              <div className="field">
                <label htmlFor="car">Fahrzeug</label>
                <select id="car" value={carId} onChange={(event) => setCarId(event.target.value)} required>
                  {cars.map((car) => (
                    <option key={car.id} value={car.id}>
                      {car.make} {car.model} · {car.licensePlate} · {car.mileage.toLocaleString("de-CH")} km
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label htmlFor="scheduledStart">Von</label>
                <input id="scheduledStart" type="datetime-local" value={scheduledStart}
                  onChange={(event) => setScheduledStart(event.target.value)} required />
              </div>
              <div className="field">
                <label htmlFor="scheduledEnd">Bis</label>
                <input id="scheduledEnd" type="datetime-local" value={scheduledEnd}
                  onChange={(event) => setScheduledEnd(event.target.value)} required />
              </div>
            </div>
            <div className="row row-end">
              <button type="submit" className="btn-primary">Fahrzeug buchen</button>
            </div>
          </form>
        )}
      </section>

      <section>
        <h2>Meine Buchungen</h2>
        {loading ? <p className="loading">Buchungen werden geladen …</p> : bookings.length === 0 ? (
          <p className="empty">Du hast noch keine Buchungen.</p>
        ) : (
          <ul className="list">
            {bookings.map((booking) => (
              <li key={booking.id}>
                <span className="title">
                  <strong>{booking.car.make} {booking.car.model}</strong>
                  <small>{booking.car.licensePlate} · {new Date(booking.scheduledStart).toLocaleString("de-CH")} – {new Date(booking.scheduledEnd).toLocaleString("de-CH")}</small>
                </span>
                {booking.status === "BOOKED" ? (
                  <button
                    type="button"
                    onClick={() => beginTrip(booking)}
                  >
                    Fahrt abschliessen
                  </button>
                ) : booking.status === "CANCELLED" ? (
                  <span className="badge badge-danger">Storniert</span>
                ) : <span className="badge badge-success">Abgeschlossen</span>}
              </li>
            ))}
          </ul>
        )}
      </section>
      {isAdmin && (
        <section>
          <h2>Alle Buchungen</h2>
          {allBookings.length === 0 ? (
            <p className="empty">Es gibt noch keine Buchungen.</p>
          ) : (
            <ul className="list">
              {allBookings.map((booking) => (
                <li key={booking.id}>
                  <span className="title">
                    <strong>{booking.driver} · {booking.car.make} {booking.car.model}</strong>
                    <small>{booking.car.licensePlate} · {new Date(booking.scheduledStart).toLocaleString("de-CH")} – {new Date(booking.scheduledEnd).toLocaleString("de-CH")}</small>
                  </span>
                  {booking.status === "BOOKED" ? (
                    <button type="button" className="btn-ghost" onClick={() => cancelBooking(booking)}>
                      Stornieren
                    </button>
                  ) : <span className="badge">{booking.status}</span>}
                </li>
              ))}
            </ul>
          )}
        </section>
      )}

      {finishing && (
        <section>
          <h2>Fahrt abschliessen</h2>
          <p className="muted">{finishing.car.make} {finishing.car.model} · {finishing.car.licensePlate}</p>
          <form onSubmit={completeTrip}>
            <div className="form-grid">
              <div className="field">
                <label htmlFor="startMileage">Kilometerstand bei Fahrtbeginn</label>
                <input id="startMileage" type="number" min="0" required value={startMileage}
                  onChange={(event) => setStartMileage(event.target.value)} />
              </div>
              <div className="field">
                <label htmlFor="endMileage">Kilometerstand bei Fahrtende</label>
                <input id="endMileage" type="number" min="0" required value={endMileage}
                  onChange={(event) => setEndMileage(event.target.value)} />
              </div>
            </div>
            <div className="row row-end">
              <button type="button" className="btn-ghost" onClick={() => setFinishing(null)}>Abbrechen</button>
              <button type="submit" className="btn-primary">Fahrt speichern</button>
            </div>
          </form>
        </section>
      )}
    </>
  );
}

export default BookingsPage;
