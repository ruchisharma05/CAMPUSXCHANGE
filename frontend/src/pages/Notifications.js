import React, { useEffect, useState } from 'react';
import { notificationAPI } from '../services/api';
import { useNotifications } from '../contexts/NotificationContext';

const Notifications = () => {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const { clearNotificationBadge, refreshUnreadState } = useNotifications();

  const loadNotifications = async () => {
    setLoading(true);
    try {
      const data = await notificationAPI.list();
      setItems(data || []);
    } catch (error) {
      console.error('Failed to load notifications', error);
      setItems([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadNotifications();
  }, []);

  const markRead = async (id) => {
    try {
      await notificationAPI.markRead(id);
      await loadNotifications();
      await refreshUnreadState();
    } catch (error) {
      console.error('Failed to mark notification as read', error);
    }
  };

  const markAll = async () => {
    await clearNotificationBadge();
    await loadNotifications();
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <main className="container mx-auto px-6 py-8">
        <div className="flex items-center justify-between mb-6">
          <h1 className="text-3xl font-bold text-slate-900">Notifications</h1>
          <button type="button" onClick={markAll} className="px-4 py-2 rounded-lg border border-slate-300 bg-white">
            Mark all as read
          </button>
        </div>

        {loading ? (
          <div className="text-slate-500">Loading notifications...</div>
        ) : items.length === 0 ? (
          <div className="bg-white border border-slate-200 rounded-xl p-6 text-slate-600">No notifications yet.</div>
        ) : (
          <div className="space-y-3">
            {items.map((item) => (
              <div key={item.id} className="bg-white border border-slate-200 rounded-xl p-4 flex items-start justify-between gap-4">
                <div>
                  <div className="font-semibold text-slate-900">{item.title}</div>
                  <div className="text-sm text-slate-600 mt-1">{item.body}</div>
                  <div className="text-xs text-slate-500 mt-2">{new Date(item.createdAt).toLocaleString()}</div>
                </div>
                {!item.read && (
                  <button type="button" onClick={() => markRead(item.id)} className="px-3 py-2 rounded-lg border border-slate-300">
                    Mark read
                  </button>
                )}
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
};

export default Notifications;
