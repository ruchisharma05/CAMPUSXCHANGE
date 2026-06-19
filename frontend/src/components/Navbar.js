import React from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useNotifications } from '../contexts/NotificationContext';

const Navbar = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { logout, user } = useAuth();
  const { unreadConversations, unreadNotifications } = useNotifications();

  const handleLogout = (e) => {
    e.preventDefault();
    e.stopPropagation();
    
    logout();
    
    setTimeout(() => {
      navigate('/login', { replace: true });
    }, 50);
  };

  const isActive = (path) => location.pathname === path;

  return (
    <nav className="glass-nav">
      <div className="container mx-auto px-6">
        <div className="flex items-center justify-between h-20">
          <Link to="/browse" className="flex items-center gap-4">
            <div className="w-12 h-12 rounded-2xl bg-gradient-primary flex items-center justify-center text-white text-2xl font-bold shadow-glass-lg">
              🎓
            </div>
            <span className="text-2xl font-bold bg-gradient-primary bg-clip-text text-transparent">
              CampusXChange
            </span>
          </Link>

          <div className="flex items-center gap-3">
            <Link
              to="/browse"
              className={`px-5 py-2.5 rounded-xl font-semibold transition-colors duration-150 relative ${
                isActive('/browse')
                  ? 'bg-glass-bg-light text-glass-text-primary shadow-glass border border-glass-border-light'
                  : 'text-glass-text-secondary hover:text-glass-text-primary hover:bg-glass-bg-card rounded-xl'
              }`}
            >
              Browse
            </Link>
            <Link
              to="/my-listings"
              className={`px-5 py-2.5 rounded-xl font-semibold transition-colors duration-150 relative ${
                isActive('/my-listings')
                  ? 'bg-glass-bg-light text-glass-text-primary shadow-glass border border-glass-border-light'
                  : 'text-glass-text-secondary hover:text-glass-text-primary hover:bg-glass-bg-card rounded-xl'
              }`}
            >
              My Listings
            </Link>
            <Link
              to="/conversations"
              className={`px-5 py-2.5 rounded-xl font-semibold transition-colors duration-150 relative ${
                isActive('/conversations')
                  ? 'bg-glass-bg-light text-glass-text-primary shadow-glass border border-glass-border-light'
                  : 'text-glass-text-secondary hover:text-glass-text-primary hover:bg-glass-bg-card rounded-xl'
              }`}
            >
              Conversations
              {unreadConversations > 0 && (
                <span className="absolute -top-1 -right-1 bg-glass-accent-secondary text-white text-xs font-bold rounded-full h-5 w-5 flex items-center justify-center animate-pulse shadow-glow-pink">
                  {unreadConversations}
                </span>
              )}
            </Link>
            <Link
              to="/trades"
              className={`px-5 py-2.5 rounded-xl font-semibold transition-colors duration-150 relative ${
                isActive('/trades')
                  ? 'bg-glass-bg-light text-glass-text-primary shadow-glass border border-glass-border-light'
                  : 'text-glass-text-secondary hover:text-glass-text-primary hover:bg-glass-bg-card rounded-xl'
              }`}
            >
              My Trades
            </Link>
            <Link
              to="/notifications"
              className={`px-5 py-2.5 rounded-xl font-semibold transition-colors duration-150 relative ${
                isActive('/notifications')
                  ? 'bg-glass-bg-light text-glass-text-primary shadow-glass border border-glass-border-light'
                  : 'text-glass-text-secondary hover:text-glass-text-primary hover:bg-glass-bg-card rounded-xl'
              }`}
            >
              Notifications
              {unreadNotifications > 0 && (
                <span className="absolute -top-1 -right-1 bg-glass-accent-secondary text-white text-xs font-bold rounded-full h-5 w-5 flex items-center justify-center animate-pulse shadow-glow-pink">
                  {unreadNotifications}
                </span>
              )}
            </Link>
            <Link
              to="/favorites"
              className={`px-5 py-2.5 rounded-xl font-semibold transition-colors duration-150 ${
                isActive('/favorites')
                  ? 'bg-glass-bg-light text-glass-text-primary shadow-glass border border-glass-border-light'
                  : 'text-glass-text-secondary hover:text-glass-text-primary hover:bg-glass-bg-card rounded-xl'
              }`}
            >
              Favorites
            </Link>
            <Link
              to="/reviews"
              className={`px-5 py-2.5 rounded-xl font-semibold transition-colors duration-150 ${
                isActive('/reviews')
                  ? 'bg-glass-bg-light text-glass-text-primary shadow-glass border border-glass-border-light'
                  : 'text-glass-text-secondary hover:text-glass-text-primary hover:bg-glass-bg-card rounded-xl'
              }`}
            >
              Reviews
            </Link>
            <Link
              to="/profile"
              className={`px-5 py-2.5 rounded-xl font-semibold transition-colors duration-150 ${
                isActive('/profile')
                  ? 'bg-glass-bg-light text-glass-text-primary shadow-glass border border-glass-border-light'
                  : 'text-glass-text-secondary hover:text-glass-text-primary hover:bg-glass-bg-card rounded-xl'
              }`}
            >
              Profile
            </Link>
          </div>

          <div className="flex items-center gap-4">
            <span className="text-glass-text-secondary text-sm hidden md:block px-4 py-2 rounded-xl bg-glass-bg-card border border-glass-border">
              {user?.firstName || 'User'}
            </span>
            <button 
              type="button"
              onClick={handleLogout} 
              className="btn btn-secondary text-sm"
              aria-label="Logout"
            >
              Logout
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
