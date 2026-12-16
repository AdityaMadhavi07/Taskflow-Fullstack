import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8082/api', // Agar Codespaces use kar rahe hain toh forwarded URL rakhein
    headers: {
        'Content-Type': 'application/json',
    },
});

// REQUEST INTERCEPTOR: Har API request bhejne se theek pehle chalega
api.interceptors.request.use(
    (config) => {
        // Browser ke localStorage se JWT token nikalein
        const token = localStorage.getItem('token');
        // Agar token maujood hai, toh Authorization header mein 'Bearer <token>' attach kar dein
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

export default api;
