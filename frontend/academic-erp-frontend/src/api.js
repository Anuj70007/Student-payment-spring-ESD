import axios from "axios";

const API_URL = process.env.REACT_APP_API_URL || "http://localhost:8082";

export function createApiClient(jwt) {
  const instance = axios.create({
    baseURL: API_URL,
    headers: {
      "Content-Type": "application/json",
    },
  });

  if (jwt) {
    instance.defaults.headers.common["Authorization"] = `Bearer ${jwt}`;
  }

  return instance;
}

// backend auth call: send google idToken, receive app JWT + studentId
export async function exchangeGoogleToken(googleIdToken) {
  const api = axios.create({ baseURL: API_URL });
  const resp = await api.post("/auth/google", { idToken: googleIdToken });
  return resp.data; // expect { token: "...", studentId: ... }
}
