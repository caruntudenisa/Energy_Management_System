import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './components/Login';
import AdminDashboard from './components/AdminDashboard';
import ClientDashboard from './components/ClientDashboard';

function App() {
    return (
        <Router>
            <Routes>
                <Route path="/" element={<Login />} />
                <Route path="/admin" element={<AdminDashboard />} />
                <Route path="/client" element={<ClientDashboard />} />
            </Routes>
        </Router>
    );
}

//in functie de unde ma aflu, sunt trimis pe admin sau client sau ruta coresp

export default App;
