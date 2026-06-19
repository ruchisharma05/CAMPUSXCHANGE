import React, { createContext, useContext, useState, useEffect, useRef, useCallback } from 'react';
import { useAuth } from './AuthContext';
import { conversationAPI, notificationAPI } from '../services/api';

const NotificationContext = createContext();

export const useNotifications = () => {
  const context = useContext(NotificationContext);
  if (!context) {
    throw new Error('useNotifications must be used within NotificationProvider');
  }
  return context;
};

export const NotificationProvider = ({ children }) => {
  const { isAuthenticated } = useAuth();
  const [notifications, setNotifications] = useState([]);
  const [unreadConversations, setUnreadConversations] = useState(0);
  const [unreadNotifications, setUnreadNotifications] = useState(0);
  const lastUnreadNotificationsRef = useRef(0);
  const intervalRef = useRef(null);

  const showNotification = useCallback((title, message) => {
    // Create a simple in-app notification
    const notification = {
      id: Date.now(),
      title,
      message,
      timestamp: new Date(),
    };
    setNotifications(prev => [notification, ...prev]);

    // Auto-remove after 5 seconds
    setTimeout(() => {
      setNotifications(prev => prev.filter(n => n.id !== notification.id));
    }, 5000);
  }, []);

  const refreshUnreadState = useCallback(async () => {
    try {
      if (!isAuthenticated) {
        setUnreadConversations(0);
        setUnreadNotifications(0);
        return;
      }

      const [conversationSummary, unreadData] = await Promise.all([
        conversationAPI.list(),
        notificationAPI.unreadCount(),
      ]);

      const conversationUnread = (conversationSummary || []).reduce(
        (sum, conversation) => sum + (conversation.unreadCount || 0),
        0
      );
      setUnreadConversations(conversationUnread);

      const currentUnreadNotifications = unreadData?.unreadCount || 0;
      if (
        currentUnreadNotifications > lastUnreadNotificationsRef.current &&
        lastUnreadNotificationsRef.current > 0
      ) {
        const delta = currentUnreadNotifications - lastUnreadNotificationsRef.current;
        showNotification('New Notification', `You have ${delta} new notification${delta > 1 ? 's' : ''}.`);
      }
      lastUnreadNotificationsRef.current = currentUnreadNotifications;
      setUnreadNotifications(currentUnreadNotifications);
    } catch (error) {
      console.error('Error refreshing notification state:', error);
    }
  }, [isAuthenticated, showNotification]);

  useEffect(() => {
    if (!isAuthenticated) {
      return;
    }

    refreshUnreadState();

    intervalRef.current = setInterval(() => {
      refreshUnreadState();
    }, 10000);

    return () => {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
      }
    };
  }, [isAuthenticated, refreshUnreadState]);

  const clearConversationNotifications = () => {
    setUnreadConversations(0);
  };

  const clearNotificationBadge = async () => {
    try {
      await notificationAPI.markAllRead();
      setUnreadNotifications(0);
      lastUnreadNotificationsRef.current = 0;
    } catch (error) {
      console.error('Error clearing notifications:', error);
    }
  };

  return (
    <NotificationContext.Provider
      value={{
        notifications,
        unreadConversations,
        unreadNotifications,
        clearConversationNotifications,
        clearNotificationBadge,
        refreshUnreadState,
      }}
    >
      {children}
    </NotificationContext.Provider>
  );
};

