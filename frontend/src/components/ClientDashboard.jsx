import React, { useEffect, useState } from 'react';
import { jwtDecode } from 'jwt-decode';
import api from '../api/axios';
import { useNavigate } from 'react-router-dom';
import EnergyChart from './EnergyChart';
import ChatWidget from './ChatWidget';
import NotificationToast from './NotificationToast';

const ClientDashboard = () => {
    const [devices, setDevices] = useState([]);
    const [selectedDevice, setSelectedDevice] = useState(null);
    const navigate = useNavigate();

    useEffect(() => {
        const fetchDevices = async () => {
            try {
                const token = localStorage.getItem('token');
                if (!token) {
                    navigate('/');
                    return;
                }
                const decoded = jwtDecode(token);
                const userId = decoded.userId;

                const response = await api.get(`/devices/user/${userId}`);
                setDevices(response.data);
            } catch (err) {
                console.error('Failed to fetch devices', err);
            }
        };

        fetchDevices();
    }, [navigate]);

    const handleLogout = () => {
        localStorage.removeItem('token');
        navigate('/');
    };

    return (
        <div>
            <h1>Client Dashboard</h1>
            <button onClick={handleLogout}>Logout</button>
            <div className="card">
                <h2>My Devices</h2>
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Name</th>
                            <th>Description</th>
                            <th>Address</th>
                            <th>Max Consumption</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        {devices.map(device => (
                            <tr key={device.id}>
                                <td>{device.id}</td>
                                <td>{device.name}</td>
                                <td>{device.description}</td>
                                <td>{device.address}</td>
                                <td>{device.maxHourlyEnergyConsumption}</td>
                                <td>
                                    <button onClick={() => setSelectedDevice(device.id)}>View Consumption</button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>

            {selectedDevice && <EnergyChart deviceId={selectedDevice} />}
            <NotificationToast />
            {localStorage.getItem('token') && <ChatWidget userId={jwtDecode(localStorage.getItem('token')).userId} isAdmin={false} />}
        </div>
    );
};

export default ClientDashboard;
