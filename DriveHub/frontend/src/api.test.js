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
    loginAs("lea");
    const fakeFetch = serverAnswers(200);

    await apiFetch("/games/mine");

    expect(fakeFetch).toHaveBeenCalledWith("http://localhost:8080/api/games/mine", {
      headers: { Authorization: "Bearer token-von-lea" },
    });
  });

  it("meldet bei 401 ab", async () => {
    loginAs("lea");
    serverAnswers(401);
    const logout = vi.fn();
    setUnauthorizedHandler(logout);

    await apiFetch("/users/me");

    expect(logout).toHaveBeenCalledTimes(1);
  });

  it("meldet bei 403 nicht ab", async () => {
    loginAs("lea");
    serverAnswers(403);
    const logout = vi.fn();
    setUnauthorizedHandler(logout);

    const response = await apiFetch("/users");

    expect(response.status).toBe(403);
    expect(logout).not.toHaveBeenCalled();
  });
});