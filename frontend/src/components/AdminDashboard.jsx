import React, { useEffect, useState } from 'react';
import api from '../api/axios';
import { useNavigate } from 'react-router-dom';
import { jwtDecode } from 'jwt-decode';
import ChatWidget from './ChatWidget';
const AdminDashboard = () => {
    const [users, setUsers] = useState([]);
    const [devices, setDevices] = useState([]);
    const [view, setView] = useState('users');
    const navigate = useNavigate();


    const [editingUser, setEditingUser] = useState(null);
    const [editingDevice, setEditingDevice] = useState(null);
    const [userForm, setUserForm] = useState({ username: '', password: '', role: 'CLIENT' });
    const [deviceForm, setDeviceForm] = useState({ name: '', description: '', address: '', maxHourlyEnergyConsumption: '', userId: '' });

    useEffect(() => {
        fetchUsers();
        fetchDevices();
    }, []);

    const fetchUsers = async () => {
        try {
            const res = await api.get('/auth/users');
            setUsers(res.data);
        } catch (err) {
            console.error(err);
        }
    };

    const fetchDevices = async () => {
        try {
            const res = await api.get('/devices');
            setDevices(res.data);
        } catch (err) {
            console.error(err);
        }
    };

    const handleLogout = () => {
        localStorage.removeItem('token');
        navigate('/');
    };


    const handleUserSubmit = async (e) => {
        e.preventDefault();
        try {
            if (editingUser) {
                // Update via auth-service
                await api.put(`/auth/update/${editingUser.username}`, userForm);
            } else {
                // Create via auth-service (which handles both DBs)
                await api.post('/auth/register', userForm);
            }
            setEditingUser(null);
            setUserForm({ username: '', password: '', role: 'CLIENT' });
            fetchUsers();
        } catch (err) {
            alert('Operation failed: ' + (err.response?.data?.error || err.message));
        }
    };

    const handleDeleteUser = async (id) => {
        const userToDelete = users.find(u => u.id === id);
        if (userToDelete && window.confirm(`Are you sure you want to delete user ${userToDelete.username}?`)) {
            try {
                await api.delete(`/auth/delete/${userToDelete.username}`);
                fetchUsers();
            } catch (err) {
                alert('Delete failed: ' + (err.response?.data?.error || err.message));
            }
        }
    };

    const startEditUser = (user) => {
        setEditingUser(user);
        setUserForm({ username: user.username, password: user.password, role: user.role });
    };


    const handleDeviceSubmit = async (e) => {
        e.preventDefault();
        try {
            if (editingDevice) {
                await api.put(`/devices/${editingDevice.id}`, deviceForm);
            } else {
                await api.post('/devices', deviceForm);
            }
            setEditingDevice(null);
            setDeviceForm({ name: '', description: '', address: '', maxHourlyEnergyConsumption: '', userId: '' });
            fetchDevices();
        } catch (err) {
            alert('Operation failed');
        }
    };

    const handleDeleteDevice = async (id) => {
        if (window.confirm('Are you sure?')) {
            await api.delete(`/devices/${id}`);
            fetchDevices();
        }
    };

    const startEditDevice = (device) => {
        setEditingDevice(device);
        setDeviceForm({
            name: device.name,
            description: device.description,
            address: device.address,
            maxHourlyEnergyConsumption: device.maxHourlyEnergyConsumption,
            userId: device.userId || ''
        });
    };

    return (
        <div>
            <h1>Admin Dashboard</h1>
            <button onClick={handleLogout}>Logout</button>
            <div style={{ marginTop: '20px' }}>
                <button onClick={() => setView('users')} style={{ marginRight: '10px', background: view === 'users' ? '#646cff' : '' }}>Manage Users</button>
                <button onClick={() => setView('devices')} style={{ background: view === 'devices' ? '#646cff' : '' }}>Manage Devices</button>
            </div>

            {view === 'users' && (
                <div className="card">
                    <h3>{editingUser ? 'Edit User' : 'Add User'}</h3>
                    <form onSubmit={handleUserSubmit}>
                        <input placeholder="Username" value={userForm.username} onChange={e => setUserForm({ ...userForm, username: e.target.value })} required />
                        <input placeholder="Password" value={userForm.password} onChange={e => setUserForm({ ...userForm, password: e.target.value })} required />
                        <select value={userForm.role} onChange={e => setUserForm({ ...userForm, role: e.target.value })}>
                            <option value="CLIENT">CLIENT</option>
                            <option value="ADMIN">ADMIN</option>
                        </select>
                        <button type="submit">{editingUser ? 'Update' : 'Create'}</button>
                        {editingUser && <button type="button" onClick={() => { setEditingUser(null); setUserForm({ username: '', password: '', role: 'CLIENT' }); }}>Cancel</button>}
                    </form>

                    <table>
                        <thead><tr><th>ID</th><th>Username</th><th>Role</th><th>Actions</th></tr></thead>
                        <tbody>
                            {users.map(u => (
                                <tr key={u.id}>
                                    <td>{u.id}</td>
                                    <td>{u.username}</td>
                                    <td>{u.role}</td>
                                    <td>
                                        <button onClick={() => startEditUser(u)}>Edit</button>
                                        <button onClick={() => handleDeleteUser(u.id)} style={{ background: 'red' }}>Delete</button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}

            {view === 'devices' && (
                <div className="card">
                    <h3>{editingDevice ? 'Edit Device' : 'Add Device'}</h3>
                    <form onSubmit={handleDeviceSubmit}>
                        <input placeholder="Name" value={deviceForm.name} onChange={e => setDeviceForm({ ...deviceForm, name: e.target.value })} required />
                        <input placeholder="Description" value={deviceForm.description} onChange={e => setDeviceForm({ ...deviceForm, description: e.target.value })} required />
                        <input placeholder="Address" value={deviceForm.address} onChange={e => setDeviceForm({ ...deviceForm, address: e.target.value })} required />
                        <input type="number" placeholder="Max Consumption" value={deviceForm.maxHourlyEnergyConsumption} onChange={e => setDeviceForm({ ...deviceForm, maxHourlyEnergyConsumption: e.target.value })} required />
                        <select value={deviceForm.userId} onChange={e => setDeviceForm({ ...deviceForm, userId: e.target.value })}>
                            <option value="">Select User</option>
                            {users.map(u => <option key={u.id} value={u.id}>{u.username}</option>)}
                        </select>
                        <button type="submit">{editingDevice ? 'Update' : 'Create'}</button>
                        {editingDevice && <button type="button" onClick={() => { setEditingDevice(null); setDeviceForm({ name: '', description: '', address: '', maxHourlyEnergyConsumption: '', userId: '' }); }}>Cancel</button>}
                    </form>

                    <table>
                        <thead><tr><th>ID</th><th>Name</th><th>Address</th><th>Max Cons.</th><th>User ID</th><th>Actions</th></tr></thead>
                        <tbody>
                            {devices.map(d => (
                                <tr key={d.id}>
                                    <td>{d.id}</td>
                                    <td>{d.name}</td>
                                    <td>{d.address}</td>
                                    <td>{d.maxHourlyEnergyConsumption}</td>
                                    <td>{d.userId}</td>
                                    <td>
                                        <button onClick={() => startEditDevice(d)}>Edit</button>
                                        <button onClick={() => handleDeleteDevice(d.id)} style={{ background: 'red' }}>Delete</button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
            {localStorage.getItem('token') && <ChatWidget userId={jwtDecode(localStorage.getItem('token')).userId} isAdmin={true} />}
        </div>
    );
};

export default AdminDashboard;
