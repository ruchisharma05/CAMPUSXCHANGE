import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { listingAPI } from '../services/api';
import { resolveListingImage } from '../utils/listingImages';

const statusStyles = {
  AVAILABLE: 'bg-emerald-100 text-emerald-700 border-emerald-200',
  PENDING_TRADE: 'bg-amber-100 text-amber-700 border-amber-200',
  SOLD: 'bg-slate-200 text-slate-700 border-slate-300',
  REMOVED: 'bg-slate-200 text-slate-700 border-slate-300',
};

const ListingDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [listing, setListing] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedImageIndex, setSelectedImageIndex] = useState(0);
  const [isSaved, setIsSaved] = useState(false);
  const [actionMessage, setActionMessage] = useState('');

  const savedListingsKey = `campusxchange:saved-listings:${user?.userId || 'guest'}`;

  const toAbsoluteUrl = (url) => {
    if (!url) return '';
    try {
      const base = process.env.REACT_APP_API_URL || (typeof window !== 'undefined' ? window.location.origin : '');
      return new URL(url, base).toString();
    } catch (err) {
      return url;
    }
  };

  useEffect(() => {
    const loadListing = async () => {
      setLoading(true);
      setError('');
      try {
        const data = await listingAPI.getById(id);
        setListing(data);
      } catch (err) {
        console.error('Failed to load listing details', err);
        setError('Listing details could not be loaded.');
        setListing(null);
      } finally {
        setLoading(false);
      }
    };

    loadListing();
  }, [id]);

  useEffect(() => {
    if (!listing) return;

    const saved = JSON.parse(localStorage.getItem(savedListingsKey) || '[]');
    setIsSaved(saved.includes(listing.id));
    setSelectedImageIndex(0);
  }, [listing, savedListingsKey]);

  const listingId = listing?.id ?? id ?? 'unknown';
  const listingTitle = listing?.title || 'Listing';
  const mainImage = resolveListingImage(listing);
  const images = (listing?.images || []).map((image) => ({
    ...image,
    url: toAbsoluteUrl(image.url),
  }));

  const galleryImages = [
    {
      id: `front-end-${listingId}`,
      src: mainImage.src,
      alt: listingTitle,
    },
    ...images.map((image) => ({
      id: image.id,
      src: image.url,
      alt: image.imageName || listingTitle,
    })),
  ];

  const selectedImage = galleryImages[selectedImageIndex] || galleryImages[0];
  const ownerName = listing?.owner ? `${listing.owner.firstName} ${listing.owner.lastName}` : 'Unknown owner';
  const campusLocation = listing?.owner?.university || 'Campus location not specified';

  const setSavedListings = (updater) => {
    const current = JSON.parse(localStorage.getItem(savedListingsKey) || '[]');
    const next = typeof updater === 'function' ? updater(current) : updater;
    localStorage.setItem(savedListingsKey, JSON.stringify(next));
    if (listing) {
      setIsSaved(next.includes(listing.id));
    }
  };

  const handleSaveListing = () => {
    if (!listing) return;

    setSavedListings((current) => {
      if (current.includes(listing.id)) {
        setActionMessage('Listing removed from saved items.');
        return current.filter((savedId) => savedId !== listing.id);
      }

      setActionMessage('Listing saved locally.');
      return [...current, listing.id];
    });
  };

  const openConversationDraft = (messageText) => {
    if (!listing?.owner?.userId) return;

    navigate('/conversations', {
      state: {
        targetUserId: listing.owner.userId,
        draftMessage: messageText,
      },
    });
  };

  const handleShareListing = async () => {
    if (!listing) return;

    const shareUrl = `${window.location.origin}/listing/${listing.id}`;
    const payload = {
      title: listing.title,
      text: `Check out ${listing.title} on CampusXchange.`,
      url: shareUrl,
    };

    try {
      if (navigator.share) {
        await navigator.share(payload);
      } else {
        await navigator.clipboard.writeText(shareUrl);
        setActionMessage('Listing link copied to clipboard.');
      }
    } catch (err) {
      if (navigator.clipboard) {
        await navigator.clipboard.writeText(shareUrl);
        setActionMessage('Listing link copied to clipboard.');
      }
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50">
        <main className="container mx-auto px-6 py-8">
          <div className="text-slate-500">Loading listing details...</div>
        </main>
      </div>
    );
  }

  if (error || !listing) {
    return (
      <div className="min-h-screen bg-gray-50">
        <main className="container mx-auto px-6 py-8 space-y-4">
          <button
            type="button"
            onClick={() => navigate('/browse')}
            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            ← Back to marketplace
          </button>
          <div className="bg-white border border-slate-200 rounded-xl p-6 text-slate-600">{error || 'Listing not found.'}</div>
        </main>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-white to-violet-50">
      <main className="container mx-auto px-4 sm:px-6 py-6 sm:py-8">
        <div className="mb-5 flex items-center justify-between gap-4">
          <button
            type="button"
            onClick={() => navigate('/browse')}
            className="inline-flex items-center gap-2 rounded-full border border-slate-300 bg-white px-4 py-2 text-sm font-semibold text-slate-700 shadow-sm transition hover:-translate-y-0.5 hover:bg-slate-50"
          >
            ← Back to marketplace
          </button>
          {actionMessage && <div className="text-sm text-slate-600">{actionMessage}</div>}
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-5 gap-6">
          <section className="lg:col-span-3 space-y-4">
            <div className="glass-card overflow-hidden">
              <div className="relative aspect-[4/3] bg-slate-100">
                {selectedImage ? (
                  <img
                    src={selectedImage.src}
                    alt={selectedImage.alt}
                    className="h-full w-full object-cover"
                  />
                ) : (
                  <div className="flex h-full w-full items-center justify-center bg-gradient-to-br from-violet-100 via-white to-pink-100 p-8 text-center">
                    <div>
                      <div className="mx-auto mb-3 flex h-20 w-20 items-center justify-center rounded-3xl bg-gradient-primary text-3xl text-white shadow-glass-xl">
                        {listing.title.charAt(0)}
                      </div>
                      <h2 className="text-2xl font-bold text-slate-900">{listing.title}</h2>
                      <p className="mt-2 text-slate-500">No uploaded image yet. Product preview will appear here once images are added.</p>
                    </div>
                  </div>
                )}
              </div>

              {galleryImages.length > 1 && (
                <div className="border-t border-slate-200 p-4">
                  <div className="flex gap-3 overflow-x-auto pb-1">
                    {galleryImages.map((image, index) => (
                      <button
                        key={image.id || image.url || index}
                        type="button"
                        onClick={() => setSelectedImageIndex(index)}
                        className={`h-20 w-20 shrink-0 overflow-hidden rounded-xl border-2 transition ${
                          index === selectedImageIndex
                            ? 'border-violet-500 ring-2 ring-violet-200'
                            : 'border-slate-200 hover:border-slate-300'
                        }`}
                      >
                        <img src={image.src} alt={image.alt || `${listing.title} ${index + 1}`} className="h-full w-full object-cover" />
                      </button>
                    ))}
                  </div>
                </div>
              )}
            </div>

            <div className="glass-card p-6">
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <div className="mb-2 text-sm uppercase tracking-[0.24em] text-slate-500">{listing.categoryName || 'Marketplace listing'}</div>
                  <h1 className="text-3xl font-bold text-slate-900">{listing.title}</h1>
                </div>
                <div className={`rounded-full border px-4 py-2 text-sm font-semibold ${statusStyles[listing.status] || statusStyles.AVAILABLE}`}>
                  {listing.status?.replaceAll('_', ' ') || 'AVAILABLE'}
                </div>
              </div>

              <div className="mt-5 grid grid-cols-2 sm:grid-cols-3 gap-3">
                <div className="rounded-2xl border border-slate-200 bg-white p-4">
                  <div className="text-xs uppercase tracking-wide text-slate-500">Price</div>
                  <div className="mt-1 text-lg font-semibold text-slate-900">{listing.estimatedValueTag || 'Not listed'}</div>
                </div>
                <div className="rounded-2xl border border-slate-200 bg-white p-4">
                  <div className="text-xs uppercase tracking-wide text-slate-500">Condition</div>
                  <div className="mt-1 text-lg font-semibold text-slate-900">{listing.condition || 'Not specified'}</div>
                </div>
                <div className="rounded-2xl border border-slate-200 bg-white p-4">
                  <div className="text-xs uppercase tracking-wide text-slate-500">Campus</div>
                  <div className="mt-1 text-lg font-semibold text-slate-900">{campusLocation}</div>
                </div>
              </div>

              <div className="mt-6 space-y-4 text-slate-700">
                <div>
                  <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-500">Description</h2>
                  <p className="mt-2 leading-7 text-slate-700">{listing.description || 'No description provided.'}</p>
                </div>

                {listing.desiredExchange && (
                  <div>
                    <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-500">Desired Exchange</h2>
                    <p className="mt-2 leading-7 text-slate-700">{listing.desiredExchange}</p>
                  </div>
                )}
              </div>

              <div className="mt-6 flex flex-wrap gap-2">
                {[
                  listing.categoryName,
                  listing.type,
                  listing.condition,
                  listing.estimatedValueTag,
                  listing.desiredExchange,
                ]
                  .filter(Boolean)
                  .map((tag) => (
                    <span key={tag} className="rounded-full border border-slate-200 bg-slate-50 px-3 py-1 text-sm text-slate-600">
                      {tag}
                    </span>
                  ))}
              </div>
            </div>
          </section>

          <aside className="lg:col-span-2 space-y-4">
            <div className="glass-card p-6 sticky top-6">
              <div className="space-y-4">
                <div>
                  <div className="text-sm uppercase tracking-wide text-slate-500">Owner</div>
                  <div className="mt-1 text-xl font-bold text-slate-900">{ownerName}</div>
                  <div className="mt-1 text-sm text-slate-600">{campusLocation}</div>
                </div>

                <div className="grid grid-cols-2 gap-3">
                  <div className="rounded-2xl border border-slate-200 bg-white p-4">
                    <div className="text-xs uppercase tracking-wide text-slate-500">Posted</div>
                    <div className="mt-1 text-sm font-semibold text-slate-900">
                      {listing.createdAt ? new Date(listing.createdAt).toLocaleDateString(undefined, {
                        month: 'short',
                        day: 'numeric',
                        year: 'numeric',
                      }) : 'Recently'}
                    </div>
                  </div>
                  <div className="rounded-2xl border border-slate-200 bg-white p-4">
                    <div className="text-xs uppercase tracking-wide text-slate-500">Status</div>
                    <div className="mt-1 text-sm font-semibold text-slate-900">{listing.status?.replaceAll('_', ' ') || 'AVAILABLE'}</div>
                  </div>
                </div>

                <div className="space-y-3 pt-2">
                  <button type="button" onClick={handleSaveListing} className={`btn btn-primary w-full ${isSaved ? 'opacity-90' : ''}`}>
                    {isSaved ? '❤️ Saved Listing' : '❤️ Save Listing'}
                  </button>
                  <button
                    type="button"
                    onClick={() => openConversationDraft(`Hi ${ownerName}, I’m interested in your listing "${listing.title}".`)}
                    className="btn btn-secondary w-full"
                  >
                    💬 Message Owner
                  </button>
                  <button
                    type="button"
                    onClick={() => openConversationDraft(`Hi ${ownerName}, I’d like to request a trade for "${listing.title}".`)}
                    className="btn btn-secondary w-full"
                  >
                    🔄 Request Trade
                  </button>
                  <button type="button" onClick={handleShareListing} className="btn btn-secondary w-full">
                    📤 Share Listing
                  </button>
                </div>

                <Link to="/browse" className="block text-center text-sm font-semibold text-slate-500 hover:text-slate-700">
                  Return to marketplace
                </Link>
              </div>
            </div>
          </aside>
        </div>
      </main>
    </div>
  );
};

export default ListingDetails;