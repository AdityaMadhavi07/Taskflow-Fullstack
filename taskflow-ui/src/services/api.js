
// importing axios lib so we can send HTTP requests
import axios from 'axios';

// creating centralized axios instance, so each component need not write full URL 
const api = axios.create({
    // baseURL: '/api',
    baseURL: "http://51.20.3.145:8082/api",
    headers: {
        'Content-Type': 'application/json',
    },
});


// send login token with every req 
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');

    if (token && !config.url?.startsWith('/auth/')) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

// exporting this instance so other React Components can use 
export default api;

