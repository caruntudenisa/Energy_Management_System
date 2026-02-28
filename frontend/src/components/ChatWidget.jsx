import React, { useState, useEffect, useRef } from 'react';
import WebSocketService from '../services/WebSocketService';
import api from '../api/axios';

const ChatWidget = ({ userId, isAdmin }) => {
    const [isOpen, setIsOpen] = useState(false);
    const [messages, setMessages] = useState([]);
    const [input, setInput] = useState('');
    const [conversations, setConversations] = useState([]);
    const [selectedUser, setSelectedUser] = useState(null);
    const messagesEndRef = useRef(null);

    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    };

    useEffect(() => {
        scrollToBottom();
    }, [messages]);

    useEffect(() => {
        if (isOpen) {
            if (isAdmin) {
                fetchConversations();
            } else {
                fetchHistory(userId);
            }
        }
    }, [isOpen, isAdmin, userId]);

    useEffect(() => {
        if (selectedUser) {
            fetchHistory(selectedUser);
        }
    }, [selectedUser]);

    const fetchConversations = async () => {
        try {
            const res = await api.get('/chat/admin/conversations');
            setConversations(Array.isArray(res.data) ? res.data : []);
        } catch (err) {
            console.error('Failed to fetch conversations:', err);
        }
    };

    const fetchHistory = async (targetId) => {
        try {
            const res = await api.get(`/chat/history/${targetId}`);
            const data = Array.isArray(res.data) ? res.data : [];
            setMessages(data.map(m => ({
                ...m,
                isSelf: String(m.senderId) === String(userId)
            })));
        } catch (err) {
            console.error('Failed to fetch history:', err);
        }
    };

    useEffect(() => {
        const onConnected = () => {
            const topic = isAdmin ? '/topic/chat/ADMIN' : '/topic/chat/' + userId;
            WebSocketService.subscribe(topic, (message) => {
                if (message.senderId !== userId) {
                    if (isAdmin) {
                        // If admin, check if message is from selected user or update conversations
                        if (String(message.senderId) === String(selectedUser) || String(message.receiverId) === String(selectedUser)) {
                            setMessages(prev => [...prev, { ...message, isSelf: false }]);
                        }
                        fetchConversations();
                    } else {
                        setMessages(prev => [...prev, { ...message, isSelf: false }]);
                    }
                }
            });
        };

        if (!WebSocketService.client || !WebSocketService.connected) {
            WebSocketService.connect(onConnected);
        } else {
            onConnected();
        }
    }, [userId, isAdmin, selectedUser]);

    const sendMessage = () => {
        if (input.trim() && (selectedUser || !isAdmin)) {
            const message = {
                senderId: userId,
                content: input,
                receiverId: isAdmin ? selectedUser : 'ADMIN'
            };
            WebSocketService.sendMessage('/app/chat', message);
            setMessages(prev => [...prev, { ...message, isSelf: true }]);
            setInput('');
            if (isAdmin) fetchConversations();
        }
    };

    return (
        <div style={{ position: 'fixed', bottom: '20px', right: '20px', zIndex: 9999 }}>
            {!isOpen && (
                <button onClick={() => setIsOpen(true)} style={{
                    padding: '15px 25px',
                    borderRadius: '30px',
                    background: '#007bff',
                    color: 'white',
                    border: 'none',
                    cursor: 'pointer',
                    boxShadow: '0 4px 8px rgba(0,0,0,0.2)',
                    fontSize: '16px',
                    fontWeight: 'bold'
                }}>
                    Chat
                </button>
            )}
            {isOpen && (
                <div style={{ width: isAdmin ? '500px' : '300px', height: '400px', background: 'white', border: '1px solid #ccc', borderRadius: '10px', display: 'flex', flexDirection: 'column', boxShadow: '0 8px 16px rgba(0,0,0,0.2)' }}>
                    <div style={{ padding: '10px', background: '#007bff', color: 'white', borderTopLeftRadius: '10px', borderTopRightRadius: '10px', display: 'flex', justifyContent: 'space-between' }}>
                        <span>{isAdmin ? `Chat Support - ${selectedUser || 'Select User'}` : 'Chat Support'}</span>
                        <button onClick={() => setIsOpen(false)} style={{ background: 'transparent', border: 'none', color: 'white', cursor: 'pointer' }}>X</button>
                    </div>
                    <div style={{ flex: 1, display: 'flex', overflow: 'hidden' }}>
                        {isAdmin && (
                            <div style={{ width: '150px', borderRight: '1px solid #eee', overflowY: 'auto', background: '#f8f9fa' }}>
                                <div style={{ padding: '5px', fontWeight: 'bold', fontSize: '12px', borderBottom: '1px solid #eee' }}>Users</div>
                                {Array.isArray(conversations) && conversations.map(u => (
                                    <div
                                        key={u}
                                        onClick={() => setSelectedUser(u)}
                                        style={{
                                            padding: '8px',
                                            cursor: 'pointer',
                                            background: selectedUser === u ? '#e9ecef' : 'transparent',
                                            fontSize: '14px',
                                            borderBottom: '1px solid #eee'
                                        }}
                                    >
                                        User {u}
                                    </div>
                                ))}
                            </div>
                        )}
                        <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
                            <div style={{ flex: 1, padding: '10px', overflowY: 'auto' }}>
                                {Array.isArray(messages) && messages.map((msg, idx) => (
                                    <div key={idx} style={{ textAlign: msg.isSelf ? 'right' : 'left', margin: '5px 0' }}>
                                        <span style={{ background: msg.isSelf ? '#007bff' : '#f1f1f1', color: msg.isSelf ? 'white' : 'black', padding: '5px 10px', borderRadius: '10px', display: 'inline-block', maxWidth: '80%', wordBreak: 'break-word' }}>
                                            {msg.content}
                                        </span>
                                    </div>
                                ))}
                                <div ref={messagesEndRef} />
                            </div>
                            <div style={{ padding: '10px', borderTop: '1px solid #ccc', display: 'flex' }}>
                                <input
                                    value={input}
                                    onChange={(e) => setInput(e.target.value)}
                                    onKeyPress={(e) => e.key === 'Enter' && sendMessage()}
                                    style={{ flex: 1, padding: '5px', borderRadius: '5px', border: '1px solid #ccc' }}
                                    placeholder="Type a message..."
                                    disabled={isAdmin && !selectedUser}
                                />
                                <button onClick={sendMessage} style={{ marginLeft: '5px', padding: '5px 10px', background: '#007bff', color: 'white', border: 'none', borderRadius: '5px', cursor: 'pointer' }} disabled={isAdmin && !selectedUser}>Send</button>
                            </div>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default ChatWidget;
