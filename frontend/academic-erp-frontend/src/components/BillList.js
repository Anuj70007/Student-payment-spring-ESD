import React, { useState } from "react";
import { createApiClient } from "../api";
import PayModal from "./PayModal";

export default function BillList({ bills = [], jwt, studentId, refresh }) {
  const [paying, setPaying] = useState(null);

  return (
    <div className="bill-list">
      <table>
        <thead>
          <tr>
            <th>Description</th>
            <th>Amount</th>
            <th>Total Paid</th>
            <th>Outstanding</th>
            <th>Credit</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {bills.map((b) => (
            <tr key={b.assignmentId}>
              <td>{b.description}</td>
              <td>{b.amount}</td>
              <td>{b.totalPaid ?? 0}</td>
              <td>{b.outstanding ?? 0}</td>
              <td>{b.credit ?? 0}</td>
              <td>
                <button
                  disabled={(b.outstanding ?? 0) <= 0}
                  onClick={() => setPaying(b)}
                >
                  Pay
                </button>
              </td>
            </tr>
          ))}

          {bills.length === 0 && (
            <tr>
              <td colSpan="6">No assigned bills</td>
            </tr>
          )}
        </tbody>
      </table>

      {paying && (
        <PayModal
          bill={paying}
          jwt={jwt}
          studentId={studentId}
          onClose={() => setPaying(null)}
          onPaid={() => {
            setPaying(null);
            // refresh list after payment
            refresh();
          }}
        />
      )}
    </div>
  );
}
