import React, { useEffect, useState } from 'react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import api from '../api/axios';

const EnergyChart = ({ deviceId }) => {
    const [data, setData] = useState([]);
    const [date, setDate] = useState(new Date().toISOString().split('T')[0]);

    useEffect(() => {
        if (deviceId) {
            fetchConsumption();
        }
    }, [deviceId, date]);

    const fetchConsumption = async () => {
        try {

            const res = await api.get(`/monitoring/${deviceId}?date=${date}`);



            const chartData = res.data.map(item => ({
                hour: new Date(item.timestamp).getHours(),
                consumption: item.totalConsumption
            }));


            const fullData = [];
            for (let i = 0; i < 24; i++) {
                const existing = chartData.find(d => d.hour === i);
                fullData.push({
                    hour: `${i}:00`,
                    consumption: existing ? existing.consumption : 0
                });
            }

            setData(fullData);
        } catch (err) {
            console.error("Failed to fetch consumption", err);
        }
    };

    return (
        <div className="card" style={{ marginTop: '20px' }}>
            <h3>Energy Consumption</h3>
            <input
                type="date"
                value={date}
                onChange={(e) => setDate(e.target.value)}
                style={{ marginBottom: '20px' }}
            />
            <div style={{ width: '100%', height: 300 }}>
                <ResponsiveContainer>
                    <BarChart data={data}>
                        <CartesianGrid strokeDasharray="3 3" />
                        <XAxis dataKey="hour" />
                        <YAxis />
                        <Tooltip />
                        <Legend />
                        <Bar dataKey="consumption" fill="#8884d8" name="Energy (kWh)" />
                    </BarChart>
                </ResponsiveContainer>
            </div>
        </div>
    );
};

export default EnergyChart;
