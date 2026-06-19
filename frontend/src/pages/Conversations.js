import React, { useEffect, useState } from 'react';
import { useLocation } from 'react-router-dom';
import { conversationAPI } from '../services/api';
import { useNotifications } from '../contexts/NotificationContext';

const Conversations = () => {
  const [conversations, setConversations] = useState([]);
  const [selectedConversation, setSelectedConversation] = useState(null);
  const [messages, setMessages] = useState([]);
  const [text, setText] = useState('');
  const [loading, setLoading] = useState(true);
  const location = useLocation();
  const { refreshUnreadState, clearConversationNotifications } = useNotifications();

  const loadConversations = async () => {
    setLoading(true);
    try {
      const data = await conversationAPI.list();
      setConversations(data || []);
      const targetUserId = location.state?.targetUserId;
      const matchingConversation = targetUserId
        ? (data || []).find((conversation) => conversation.otherParticipant?.userId === targetUserId)
        : null;

      if (matchingConversation) {
        setSelectedConversation(matchingConversation);
      } else if (!selectedConversation && data?.length) {
        setSelectedConversation(data[0]);
      }
    } catch (error) {
      console.error('Failed to load conversations', error);
      setConversations([]);
    } finally {
      setLoading(false);
    }
  };

  const loadMessages = async (conversationId) => {
    if (!conversationId) return;
    try {
      const data = await conversationAPI.getMessages(conversationId);
      setMessages(data || []);
    } catch (error) {
      console.error('Failed to load messages', error);
      setMessages([]);
    }
  };

  useEffect(() => {
    loadConversations();
    clearConversationNotifications();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    if (location.state?.draftMessage) {
      setText(location.state.draftMessage);
    }
  }, [location.state]);

  useEffect(() => {
    if (!selectedConversation?.conversationId) return;

    loadMessages(selectedConversation.conversationId);
    conversationAPI.markRead(selectedConversation.conversationId).then(refreshUnreadState).catch(() => {});
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedConversation?.conversationId]);

  const sendMessage = async (e) => {
    e.preventDefault();
    if (!selectedConversation || !text.trim()) return;

    try {
      await conversationAPI.sendMessage(selectedConversation.conversationId, text);
      setText('');
      await loadMessages(selectedConversation.conversationId);
      await loadConversations();
      await refreshUnreadState();
    } catch (error) {
      console.error('Failed to send message', error);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <main className="container mx-auto px-6 py-8">
        <h1 className="text-3xl font-bold text-slate-900 mb-6">Conversations</h1>
        {loading ? (
          <div className="text-slate-500">Loading conversations...</div>
        ) : (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
            <div className="bg-white border border-slate-200 rounded-xl overflow-hidden">
              {(conversations || []).map((conversation) => (
                <button
                  key={conversation.conversationId}
                  type="button"
                  onClick={() => setSelectedConversation(conversation)}
                  className={`w-full text-left px-4 py-3 border-b border-slate-100 hover:bg-slate-50 ${
                    selectedConversation?.conversationId === conversation.conversationId ? 'bg-slate-50' : ''
                  }`}
                >
                  <div className="font-semibold text-slate-900">
                    {conversation.otherParticipant?.firstName} {conversation.otherParticipant?.lastName}
                  </div>
                  <div className="text-sm text-slate-600 truncate">{conversation.lastMessagePreview || 'No messages yet'}</div>
                  {!!conversation.unreadCount && (
                    <div className="text-xs text-blue-600 mt-1">{conversation.unreadCount} unread</div>
                  )}
                </button>
              ))}
            </div>

            <div className="lg:col-span-2 bg-white border border-slate-200 rounded-xl p-4 flex flex-col h-[70vh]">
              <div className="text-sm text-slate-600 mb-3">
                {selectedConversation
                  ? `Trade status: ${selectedConversation.tradeStatus}`
                  : 'Select a conversation to view messages.'}
              </div>
              <div className="flex-1 overflow-y-auto space-y-2 border border-slate-100 rounded-lg p-3 bg-slate-50">
                {messages.map((message) => (
                  <div key={message.messageId} className="bg-white border border-slate-200 rounded-lg px-3 py-2">
                    <div className="text-slate-900">{message.text}</div>
                    <div className="text-xs text-slate-500 mt-1">{new Date(message.timestamp).toLocaleString()}</div>
                  </div>
                ))}
              </div>
              <form onSubmit={sendMessage} className="mt-3 flex gap-2">
                <input
                  value={text}
                  onChange={(e) => setText(e.target.value)}
                  placeholder="Type a message"
                  className="flex-1 px-4 py-2 rounded-lg border border-slate-300"
                />
                <button type="submit" className="px-4 py-2 rounded-lg bg-slate-900 text-white">Send</button>
              </form>
            </div>
          </div>
        )}
      </main>
    </div>
  );
};

export default Conversations;
