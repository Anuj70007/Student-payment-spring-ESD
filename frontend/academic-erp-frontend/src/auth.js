// auth.js
export function getStoredToken() {
  return localStorage.getItem("appJwt");
}

export function logout() {
  localStorage.removeItem("appJwt");
  localStorage.removeItem("studentId");
}
