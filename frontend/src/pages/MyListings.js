import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { listingAPI } from '../services/api';
import { resolveListingImage } from '../utils/listingImages';

const MyListings = () => {
  const [listings, setListings] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  const loadListings = async () => {
    setLoading(true);
    try {
      const response = await listingAPI.mine({ size: 50 });
      setListings(response?.content || []);
    } catch (error) {
      console.error('Failed to load my listings', error);
      setListings([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadListings();
  }, []);

  const removeListing = async (id) => {
    try {
      await listingAPI.remove(id);
      await loadListings();
    } catch (error) {
      console.error('Failed to remove listing', error);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <main className="container mx-auto px-6 py-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-6">My Listings</h1>
        {loading ? (
          <div className="text-slate-500">Loading your listings...</div>
        ) : listings.length === 0 ? (
          <div className="bg-white border border-slate-200 rounded-xl p-6 text-slate-600">You have no active listings.</div>
        ) : (
          <div className="space-y-3">
            {listings.map((listing) => (
              <div
                key={listing.id}
                role="link"
                tabIndex={0}
                onClick={() => navigate(`/listing/${listing.id}`)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    navigate(`/listing/${listing.id}`);
                  }
                }}
                className="bg-white border border-slate-200 rounded-xl p-4 flex flex-col sm:flex-row items-stretch sm:items-center justify-between gap-4 cursor-pointer transition-all duration-200 hover:-translate-y-0.5 hover:border-slate-300 hover:shadow-md"
              >
                <div className="flex items-center gap-4 min-w-0">
                  <div className="w-24 sm:w-28 shrink-0 overflow-hidden rounded-xl bg-slate-100">
                    <img
                      src={resolveListingImage(listing).src}
                      alt={listing.title}
                      className="aspect-[4/3] w-full object-cover"
                    />
                  </div>
                  <div className="min-w-0">
                    <div className="font-semibold text-slate-900 truncate">{listing.title}</div>
                    <div className="text-sm text-slate-600">{listing.type} • {listing.status}</div>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={(e) => {
                    e.stopPropagation();
                    removeListing(listing.id);
                  }}
                  className="px-3 py-2 rounded-lg border border-red-200 text-red-700 hover:bg-red-50"
                >
                  Remove
                </button>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
};

export default MyListings;
