import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

class WebSocketService {
    constructor() {
        this.client = null;
        this.connected = false;
    }

    connect(onConnected, onError) {
        if (this.client && this.client.active) {
            console.log('WebSocket already active');
            if (onConnected) onConnected();
            return;
        }

        this.client = new Client({
            webSocketFactory: () => new SockJS('http://localhost:8087/ws'),
            debug: (str) => {
                console.log('STOMP Debug:', str);
            },
            reconnectDelay: 5000,
            heartbeatIncoming: 4000,
            heartbeatOutgoing: 4000,
            onConnect: () => {
                console.log('Connected to WebSocket (onConnect)');
                this.connected = true;
                if (onConnected) onConnected();
            },
            onStompError: (frame) => {
                console.error('Broker reported error: ' + frame.headers['message']);
                console.error('Additional details: ' + frame.body);
                if (onError) onError(frame);
            },
            onWebSocketClose: () => {
                console.log('WebSocket connection closed');
                this.connected = false;
            }
        });

        this.client.activate();
    }

    subscribe(topic, callback) {
        if (this.client && this.connected) {
            try {
                return this.client.subscribe(topic, (message) => {
                    callback(JSON.parse(message.body));
                });
            } catch (err) {
                console.error('STOMP subscription error:', err);
                return null;
            }
        }
        return null;
    }

    sendMessage(destination, body) {
        if (this.client && this.connected) {
            this.client.publish({
                destination: destination,
                body: JSON.stringify(body)
            });
        } else {
            console.error('WebSocket is not connected');
        }
    }

    disconnect() {
        if (this.client) {
            this.client.deactivate();
        }
    }
}

export default new WebSocketService();
