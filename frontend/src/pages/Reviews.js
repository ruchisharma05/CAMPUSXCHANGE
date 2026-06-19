import React, { useEffect, useState } from 'react';
import { reviewAPI } from '../services/api';
import { useAuth } from '../contexts/AuthContext';

const Reviews = () => {
  const { getCurrentUserId } = useAuth();
  const [pending, setPending] = useState([]);
  const [received, setReceived] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    setLoading(true);
    try {
      const currentUserId = getCurrentUserId();
      if (!currentUserId) {
        setPending([]);
        setReceived([]);
        return;
      }

      const [pendingData, receivedData] = await Promise.all([
        reviewAPI.pending(),
        reviewAPI.byUser(currentUserId),
      ]);
      setPending(pendingData || []);
      setReceived(receivedData || []);
    } catch (error) {
      console.error('Failed to load reviews', error);
      setPending([]);
      setReceived([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const submitReview = async (tradeOfferId, rating) => {
    try {
      await reviewAPI.create({ tradeOfferId, rating, comment: '' });
      await loadData();
    } catch (error) {
      console.error('Failed to submit review', error);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <main className="container mx-auto px-6 py-8 space-y-8">
        <h1 className="text-3xl font-bold text-slate-900">Reviews</h1>

        {loading ? (
          <div className="text-slate-500">Loading reviews...</div>
        ) : (
          <>
            <section>
              <h2 className="text-xl font-semibold text-slate-900 mb-3">Pending Reviews</h2>
              {pending.length === 0 ? (
                <div className="bg-white border border-slate-200 rounded-xl p-5 text-slate-600">No pending reviews.</div>
              ) : (
                <div className="space-y-3">
                  {pending.map((item) => (
                    <div key={item.tradeOfferId} className="bg-white border border-slate-200 rounded-xl p-4 flex items-center justify-between gap-4">
                      <div>
                        <div className="font-medium text-slate-900">Review {item.revieweeName}</div>
                        <div className="text-sm text-slate-600">{item.offeredListingTitle} ↔ {item.requestedListingTitle}</div>
                      </div>
                      <div className="flex gap-2">
                        {[5, 4, 3, 2, 1].map((rating) => (
                          <button
                            key={rating}
                            type="button"
                            onClick={() => submitReview(item.tradeOfferId, rating)}
                            className="px-2 py-1 text-xs rounded border border-slate-300"
                          >
                            {rating}★
                          </button>
                        ))}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </section>

            <section>
              <h2 className="text-xl font-semibold text-slate-900 mb-3">Reviews About You</h2>
              {received.length === 0 ? (
                <div className="bg-white border border-slate-200 rounded-xl p-5 text-slate-600">No reviews yet.</div>
              ) : (
                <div className="space-y-3">
                  {received.map((review) => (
                    <div key={review.id} className="bg-white border border-slate-200 rounded-xl p-4">
                      <div className="font-medium text-slate-900">{review.rating} / 5</div>
                      <div className="text-sm text-slate-600 mt-1">{review.comment || 'No comment'}</div>
                    </div>
                  ))}
                </div>
              )}
            </section>
          </>
        )}
      </main>
    </div>
  );
};

export default Reviews;
