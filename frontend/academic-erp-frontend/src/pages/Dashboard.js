import React, { useEffect, useState } from "react";
import { createApiClient } from "../api";
import BillList from "../components/BillList";

export default function Dashboard({ jwt, studentId, onLogout }) {
  const [bills, setBills] = useState([]);
  const [loading, setLoading] = useState(true);
  const api = createApiClient(jwt);

  useEffect(() => {
    async function loadBills() {
      try {
        setLoading(true);
        const resp = await api.get(`/api/students/${studentId}/bills`);
        setBills(resp.data);
      } catch (err) {
        console.error(err);
        if (err.response && err.response.status === 401) {
          alert("Session expired or unauthorized. Please login again.");
          onLogout();
        } else {
          alert("Failed to load bills. See console.");
        }
      } finally {
        setLoading(false);
      }
    }
    loadBills();
  }, [jwt, studentId]); // eslint-disable-line

  return (
    <div className="dashboard">
      <header>
        <h2>Student Dashboard</h2>
        <div>
          <button onClick={onLogout}>Logout</button>
        </div>
      </header>

      <main>
        {loading ? (
          <p>Loading assigned bills…</p>
        ) : (
          <BillList bills={bills} refresh={() => window.location.reload()} jwt={jwt} studentId={studentId} />
        )}
      </main>
    </div>
  );
}
