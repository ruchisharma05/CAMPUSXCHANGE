import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { authAPI, clearStoredToken, getStoredToken, setStoredToken } from '../services/api';

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const initializeAuth = async () => {
      const token = getStoredToken();
      if (!token) {
        localStorage.removeItem('currentUser');
        setLoading(false);
        return;
      }

      try {
        const me = await authAPI.me();
        setUser(me);
        localStorage.setItem('currentUser', JSON.stringify(me));
      } catch (error) {
        clearStoredToken();
        localStorage.removeItem('currentUser');
        setUser(null);
      } finally {
        setLoading(false);
      }
    };

    initializeAuth();
  }, []);

  const login = useCallback((token, userData) => {
    setStoredToken(token);
    setUser(userData);
    localStorage.setItem('currentUser', JSON.stringify(userData));
  }, []);

  const logout = useCallback(() => {
    clearStoredToken();
    localStorage.removeItem('currentUser');
    setUser(null);
  }, []);

  const updateUser = (userData) => {
    setUser(userData);
    localStorage.setItem('currentUser', JSON.stringify(userData));
  };

  const getCurrentUserId = () => {
    // Only use the current user state, don't fallback to localStorage
    // This prevents using stale data
    if (user && (user.userId || user.id)) {
      return user.userId || user.id || null;
    }
    return null;
  };

  const value = {
    user,
    loading,
    login,
    logout,
    updateUser,
    getCurrentUserId,
    isAuthenticated: !!user,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

