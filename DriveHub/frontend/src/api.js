export const API_URL = "http://localhost:8080/api";

let handleUnauthorized = () => {};

export function setUnauthorizedHandler(handler) {
  handleUnauthorized = handler;
}

export async function apiFetch(path, options = {}) {
  const headers = {
    ...options.headers,
  };

  const saved = sessionStorage.getItem("auth");

  if (saved) {
    headers.Authorization =
      `Bearer ${JSON.parse(saved).token}`;
  }

  const response = await fetch(
    `${API_URL}${path}`,
    {
      ...options,
      headers,
    }
  );

  if (response.status === 401) {
    handleUnauthorized();
  }

  return response;
}