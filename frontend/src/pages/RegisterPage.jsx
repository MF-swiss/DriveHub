import { useState } from "react";
import { useNavigate } from "react-router";
import { API_URL } from "../api";
import { useAuth } from "../auth/useAuth";

function RegisterPage() {
  const { login } = useAuth();
  const [name, setName] = useState("");
  const [password, setPassword] = useState("");
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  async function handleSubmit(e) {
    e.preventDefault();
    setErrors({});
    setError(null);

    // Keine eigenen Regeln. Was gilt, meldet der Server.
    const credentials = JSON.stringify({ username: name, password: password });

    try {
      const response = await fetch(`${API_URL}/auth/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: credentials,
      });
      if (response.status === 400) {
        const body = await response.json();
        setErrors(body.errors);
        return;
      }
      if (response.status === 409) {
        const body = await response.json();
        setError(body.message);
        return;
      }
      if (!response.ok) {
        throw new Error(`Status ${response.status}`);
      }

      // Die Registrierung gibt kein Token, darum gleich anmelden.
      const loginResponse = await fetch(`${API_URL}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: credentials,
      });
      if (!loginResponse.ok) {
        throw new Error(`Status ${loginResponse.status}`);
      }
      const data = await loginResponse.json();
      login(data);
      navigate("/questions");
    } catch (err) {
      setError(`Die Registrierung hat nicht geklappt: ${err.message}`);
    }
  }

  return (
    <section>
      <h2>Registrieren</h2>

      {error && <p className="alert alert-error">{error}</p>}

      <form onSubmit={handleSubmit}>
        <div className={errors.username ? "field invalid" : "field"}>
          <label htmlFor="name">Name</label>
          <input
            id="name"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
          {errors.username && <span className="error">{errors.username}</span>}
        </div>

        <div className={errors.password ? "field invalid" : "field"}>
          <label htmlFor="password">Passwort</label>
          <input
            id="password"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
          {errors.password && <span className="error">{errors.password}</span>}
        </div>

        <div className="row row-end">
          <button type="submit" className="btn-primary">
            Registrieren
          </button>
        </div>
      </form>
    </section>
  );
}

export default RegisterPage;