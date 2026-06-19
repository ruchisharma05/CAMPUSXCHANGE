import React, { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { listingAPI } from '../services/api';
import { resolveListingImage } from '../utils/listingImages';

const Favorites = () => {
  const { user } = useAuth();
  const [loading, setLoading] = useState(true);
  const [listings, setListings] = useState([]);

  const savedListingsKey = `campusxchange:saved-listings:${user?.userId || 'guest'}`;

  const savedIds = useMemo(() => {
    try {
      return JSON.parse(localStorage.getItem(savedListingsKey) || '[]');
    } catch (error) {
      return [];
    }
  }, [savedListingsKey]);

  useEffect(() => {
    const loadFavorites = async () => {
      setLoading(true);
      try {
        const response = await listingAPI.list({ size: 100 });
        const allListings = response?.content || [];
        const savedListings = savedIds
          .map((savedId) => allListings.find((listing) => listing.id === savedId))
          .filter(Boolean);
        setListings(savedListings);
      } catch (error) {
        console.error('Failed to load favorites', error);
        setListings([]);
      } finally {
        setLoading(false);
      }
    };

    loadFavorites();
  }, [savedIds]);

  return (
    <div className="min-h-screen bg-gray-50">
      <main className="container mx-auto px-6 py-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-6">Favorites</h1>
        {loading ? (
          <div className="text-slate-500">Loading favorites...</div>
        ) : listings.length === 0 ? (
          <div className="bg-white border border-slate-200 rounded-xl p-6 text-slate-600">No saved listings yet.</div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {listings.map((listing) => (
              <Link
                key={listing.id}
                to={`/listing/${listing.id}`}
                className="group block h-full cursor-pointer rounded-xl border border-slate-200 bg-white p-5 shadow-sm transition-all duration-200 hover:-translate-y-1 hover:border-slate-300 hover:shadow-lg"
              >
                <div className="mb-4 overflow-hidden rounded-2xl bg-slate-100">
                  <img
                    src={resolveListingImage(listing).src}
                    alt={listing.title}
                    className="aspect-[4/3] w-full object-cover transition duration-300 group-hover:scale-[1.03]"
                  />
                </div>
                <div className="text-xs uppercase tracking-wide text-slate-500 mb-2">{listing.type}</div>
                <h2 className="text-lg font-semibold text-slate-900 transition-colors group-hover:text-slate-700">{listing.title}</h2>
                <p className="text-sm text-slate-600 mt-2 line-clamp-3">{listing.description || 'No description provided.'}</p>
              </Link>
            ))}
          </div>
        )}
      </main>
    </div>
  );
};

export default Favorites;