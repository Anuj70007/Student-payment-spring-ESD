import React, { useState } from "react";
import { createApiClient } from "../api";

export default function PayModal({ bill, jwt, studentId, onClose, onPaid }) {
  const [amount, setAmount] = useState(bill.outstanding > 0 ? bill.outstanding : 0);
  const [loading, setLoading] = useState(false);
  const api = createApiClient(jwt);

  const handlePay = async () => {
    try {
      setLoading(true);
      const payload = {
        amount: Number(amount),
        description: `Payment for bill ${bill.billId} via frontend`,
      };
      await api.post(`/api/students/${studentId}/bills/${bill.billId}/payments`, payload);
      alert("Payment successful");
      onPaid();
    } catch (err) {
      console.error(err);
      alert("Payment failed. See console.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-backdrop">
      <div className="modal">
        <h3>Pay: {bill.description}</h3>
        <div>
          <label>Amount</label>
          <input type="number" value={amount} min="0" onChange={(e) => setAmount(e.target.value)} />
        </div>

        <div className="modal-actions">
          <button onClick={onClose} disabled={loading}>Cancel</button>
          <button onClick={handlePay} disabled={loading || amount <= 0}>Pay</button>
        </div>
      </div>
    </div>
  );
}
