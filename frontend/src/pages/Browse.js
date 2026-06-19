import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { categoryAPI, listingAPI } from '../services/api';
import { resolveListingImage } from '../utils/listingImages';

const Browse = () => {
  const [keyword, setKeyword] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const [categories, setCategories] = useState([]);
  const [listings, setListings] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    setLoading(true);
    try {
      const [categoryData, listingData] = await Promise.all([
        categoryAPI.list(),
        listingAPI.list({ keyword: keyword || undefined, categoryId: categoryId || undefined, size: 30 }),
      ]);
      setCategories(categoryData || []);
      setListings(listingData?.content || []);
    } catch (error) {
      console.error('Failed to load listings', error);
      setListings([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const onSearch = (e) => {
    e.preventDefault();
    loadData();
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <main className="container mx-auto px-6 py-8">
        <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4 mb-6">
          <h1 className="text-3xl font-bold text-slate-900">Browse Listings</h1>
          <form onSubmit={onSearch} className="flex flex-col sm:flex-row gap-2 w-full md:w-auto">
            <input
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              placeholder="Search by title, description, or exchange"
              className="px-4 py-2 rounded-lg border border-slate-300 bg-white"
            />
            <select
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
              className="px-4 py-2 rounded-lg border border-slate-300 bg-white"
            >
              <option value="">All categories</option>
              {categories.map((category) => (
                <option key={category.id} value={category.id}>{category.name}</option>
              ))}
            </select>
            <button type="submit" className="px-4 py-2 rounded-lg bg-slate-900 text-white">Apply</button>
          </form>
        </div>

        {loading ? (
          <div className="text-slate-500">Loading listings...</div>
        ) : listings.length === 0 ? (
          <div className="bg-white border border-slate-200 rounded-xl p-6 text-slate-600">No listings found.</div>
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
                <div className="mt-4 flex items-center justify-between gap-3 text-sm text-slate-500">
                  <div className="truncate">Owner: {listing.owner ? `${listing.owner.firstName} ${listing.owner.lastName}` : 'Unknown'}</div>
                  <div className="shrink-0 rounded-full bg-slate-100 px-3 py-1 font-medium text-slate-700">
                    {listing.status}
                  </div>
                </div>
              </Link>
            ))}
          </div>
        )}
      </main>
    </div>
  );
};

export default Browse;
