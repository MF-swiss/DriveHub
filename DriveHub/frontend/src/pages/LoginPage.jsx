import { useState } from "react";
import { useNavigate } from "react-router";

import { API_URL } from "../api";
import { useAuth } from "../auth/useAuth";

function LoginPage() {
  const { auth, message, login, logout } = useAuth();

  const [name, setName] = useState("");
  const [password, setPassword] = useState("");
  const [errors, setErrors] = useState({});
  const [error, setError] = useState(null);

  const navigate = useNavigate();

  async function handleSubmit(e) {
    e.preventDefault();

    const newErrors = {};

    if (name.trim() === "") {
      newErrors.username = "Schreib deinen Namen.";
    }

    if (password.trim() === "") {
      newErrors.password = "Schreib dein Passwort.";
    }

    setErrors(newErrors);

    if (newErrors.username || newErrors.password) {
      return;
    }

    try {
      const response = await fetch(
        `${API_URL}/auth/login`,
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            username: name,
            password: password,
          }),
        }
      );

      if (response.status === 401) {
        const body = await response.json();
        setError(body.message);
        return;
      }

      if (!response.ok) {
        throw new Error(`Status ${response.status}`);
      }

      const data = await response.json();

      login(data);

      navigate("/questions");
    } catch (err) {
      setError(
        `Die Anmeldung hat nicht geklappt: ${err.message}`
      );
    }
  }

  if (auth) {
    return (
      <section>
        <h2>Login</h2>

        <p>
          Du bist als {auth.username} angemeldet.
        </p>

        <button onClick={logout}>
          Abmelden
        </button>
      </section>
    );
  }

  return (
    <section>
      <h2>Login</h2>

      {message && (
        <p className="alert alert-warning">
          {message}
        </p>
      )}

      {error && (
        <p className="alert alert-error">
          {error}
        </p>
      )}

      <form onSubmit={handleSubmit}>
        <div
          className={
            errors.username
              ? "field invalid"
              : "field"
          }
        >
          <label htmlFor="name">Name</label>

          <input
            id="name"
            value={name}
            onChange={(e) =>
              setName(e.target.value)
            }
          />

          {errors.username && (
            <span className="error">
              {errors.username}
            </span>
          )}
        </div>

        <div
          className={
            errors.password
              ? "field invalid"
              : "field"
          }
        >
          <label htmlFor="password">
            Passwort
          </label>

          <input
            id="password"
            type="password"
            value={password}
            onChange={(e) =>
              setPassword(e.target.value)
            }
          />

          {errors.password && (
            <span className="error">
              {errors.password}
            </span>
          )}
        </div>

        <div className="row row-end">
          <button
            type="submit"
            className="btn-primary"
          >
            Anmelden
          </button>
        </div>
      </form>
    </section>
  );
}

export default LoginPage;