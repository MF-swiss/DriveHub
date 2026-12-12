import { afterEach, describe, expect, it, vi } from "vitest";
import { apiFetch, setUnauthorizedHandler } from "./api";

function loginAs(username) {
  vi.stubGlobal("sessionStorage", {
    getItem: () => JSON.stringify({ token: `token-von-${username}`, username }),
  });
}

function serverAnswers(status) {
  const fakeFetch = vi.fn(async () => new Response(null, { status }));
  vi.stubGlobal("fetch", fakeFetch);
  return fakeFetch;
}

describe("apiFetch", () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("schickt das Token der angemeldeten Person mit", async () => {
    loginAs("driver1");
    const fakeFetch = serverAnswers(200);

    await apiFetch("/trips/mine");

    expect(fakeFetch).toHaveBeenCalledWith("http://localhost:8080/api/trips/mine", {
      headers: { Authorization: "Bearer token-von-driver1" },
    });
  });

  it("meldet bei 401 ab", async () => {
    loginAs("driver1");
    serverAnswers(401);
    const logout = vi.fn();
    setUnauthorizedHandler(logout);

    await apiFetch("/trips/mine");

    expect(logout).toHaveBeenCalledTimes(1);
  });

  it("meldet bei 403 nicht ab", async () => {
    loginAs("driver1");
    serverAnswers(403);
    const logout = vi.fn();
    setUnauthorizedHandler(logout);

    const response = await apiFetch("/cars/manage");

    expect(response.status).toBe(403);
    expect(logout).not.toHaveBeenCalled();
  });
});