import React, { useEffect, useState } from 'react';
import WebSocketService from '../services/WebSocketService';

const NotificationToast = () => {
    const [notifications, setNotifications] = useState([]);

    useEffect(() => {
        const onConnected = () => {
            WebSocketService.subscribe('/topic/alerts', (message) => {
                setNotifications(prev => [...prev, message]);
                setTimeout(() => {
                    setNotifications(prev => prev.slice(1));
                }, 5000);
            });
        };

        if (!WebSocketService.stompClient || !WebSocketService.stompClient.connected) {
            WebSocketService.connect(onConnected);
        } else {
            onConnected();
        }
    }, []);

    return (
        <div style={{ position: 'fixed', top: 20, right: 20, zIndex: 1000 }}>
            {notifications.map((note, index) => (
                <div key={index} style={{ background: 'red', color: 'white', padding: '10px', margin: '5px', borderRadius: '5px' }}>
                    <strong>Alert!</strong> Device {note.device_id} exceeded limit! Value: {note.measurement_value}
                </div>
            ))}
        </div>
    );
};

export default NotificationToast;
