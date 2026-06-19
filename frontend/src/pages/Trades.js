import React, { useEffect, useState } from 'react';
import { conversationAPI } from '../services/api';

const Trades = () => {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const data = await conversationAPI.list();
        setItems(data || []);
      } catch (error) {
        console.error('Failed to load trades', error);
        setItems([]);
      } finally {
        setLoading(false);
      }
    };

    load();
  }, []);

  return (
    <div className="min-h-screen bg-gray-50">
      <main className="container mx-auto px-6 py-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-6">My Trades</h1>
        {loading ? (
          <div className="text-slate-500">Loading trades...</div>
        ) : items.length === 0 ? (
          <div className="bg-white border border-slate-200 rounded-xl p-6 text-slate-600">No trade activity yet.</div>
        ) : (
          <div className="space-y-3">
            {items.map((trade) => (
              <div key={trade.conversationId} className="bg-white border border-slate-200 rounded-xl p-4">
                <div className="font-semibold text-slate-900">{trade.listing?.title || 'Listing'}</div>
                <div className="text-sm text-slate-600 mt-1">Counterparty: {trade.otherParticipant?.firstName} {trade.otherParticipant?.lastName}</div>
                <div className="text-sm text-slate-600">Status: {trade.tradeStatus}</div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
};

export default Trades;
