import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { jwtDecode } from 'jwt-decode';
import api from '../api/axios';

const Login = () => {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [role, setRole] = useState('CLIENT');
    const [error, setError] = useState('');
    const navigate = useNavigate();


    const handleLogin = async (e) => {
        e.preventDefault();
        try {
            const response = await api.post('/auth/login', { username, password });
            const token = response.data.token;
            localStorage.setItem('token', token);

            const decoded = jwtDecode(token);
            if (decoded.role === 'ADMIN') {
                navigate('/admin');
            } else {
                navigate('/client');
            }
        } catch (err) {
            setError('Invalid credentials');
        }
    };
    //trimite la auth service user/parola
    //primeste token si verifica rolul
    //in functie de rol sunt trimis pe admin sau client
    const handleRegister = async () => {
        try {

            await api.post('/auth/register', { username, password, role });
            alert('Registration successful! Please login.');
        } catch (err) {
            setError('Registration failed');
        }
    };

    return (
        <div className="card">
            <h2>Login</h2>
            {error && <p style={{ color: 'red' }}>{error}</p>}
            <form onSubmit={handleLogin}>
                <div>
                    <input
                        type="text"
                        placeholder="Username"
                        value={username}
                        onChange={(e) => setUsername(e.target.value)}
                    />
                </div>
                <div>
                    <input
                        type="password"
                        placeholder="Password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                    />
                </div>
                <div style={{ marginBottom: '10px' }}>
                    <select value={role} onChange={(e) => setRole(e.target.value)} style={{ width: '100%', padding: '5px' }}>
                        <option value="CLIENT">Client</option>
                        <option value="ADMIN">Admin</option>
                    </select>
                </div>
                <button type="submit">Login</button>
                <button type="button" onClick={handleRegister} style={{ marginLeft: '10px' }}>Register</button>
            </form>
        </div>
    );
};

export default Login;
