// React se useState hook import kar rahe hain form inputs aur toggle state ke liye
import { useState } from 'react';
// Centralized Axios instance (Sub-Stage 6B mein updated)
import api from '../services/api';

// 'onLoginSuccess' callback parent (App.jsx) ko batayega ki login ho gaya hai
export default function AuthForm({ onLoginSuccess }) {
    // Toggle karne ke liye ki user Login kar raha hai ya naya Account Register kar raha hai
    const [isRegisterMode, setIsRegisterMode] = useState(false);

    // Form input states
    const [name, setName] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');

    // Error ya success message dikhane ke liye
    const [feedback, setFeedback] = useState({ type: '', text: '' });
    const [loading, setLoading] = useState(false);

    // Form submit handler (Login aur Register dono handle karega)
    const handleSubmit = async (e) => {
        e.preventDefault(); // Page reload rokta hai
        setFeedback({ type: '', text: '' });
        setLoading(true);

        try {
            if (isRegisterMode) {
                // 1. REGISTER FLOW: Backend ke POST /api/auth/register par data bhejein
                await api.post('/auth/register', { name, email, password });

                // Register hone ke baad user ko Login mode par switch karein
                setFeedback({ type: 'success', text: 'Registration successful! Please login now.' });
                setIsRegisterMode(false);
                setPassword('');
            } else {
                // 2. LOGIN FLOW: Backend ke POST /api/auth/login par credentials bhejein
                const response = await api.post('/auth/login', { email, password });

                // Backend se aaya JWT token aur user info browser ke localStorage mein save karein
                // Taaki api.js ka Axios Interceptor har agli request mein ye token bhej sake
                localStorage.setItem('token', response.data.token);
                localStorage.setItem('userName', response.data.name);
                localStorage.setItem('userRole', response.data.role);

                // Parent component (App.jsx) ko notify karein taaki Dashboard khul jaye
                onLoginSuccess(response.data.token);
            }
        } catch (error) {
            // Backend se aaya error message (e.g., Bad credentials ya Duplicate email) dikhayein
            const errMsg = error.response?.data?.message || 'Authentication failed. Check credentials.';
            setFeedback({ type: 'danger', text: errMsg });
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="container d-flex justify-content-center align-items-center" style={{ minHeight: '85vh' }}>
            <div className="card shadow" style={{ width: '100%', maxWidth: '420px' }}>
                <div className="card-header bg-primary text-white text-center py-3">
                    <h4 className="mb-0 fw-bold">TaskFlow AI</h4>
                    <small>{isRegisterMode ? 'Create a New Account' : 'Sign in to Your Workspace'}</small>
                </div>

                <div className="card-body p-4">
                    {/* Alert Banner */}
                    {feedback.text && (
                        <div className={`alert alert-${feedback.type} py-2 small`}>{feedback.text}</div>
                    )}

                    <form onSubmit={handleSubmit}>
                        {/* Name field sirf Register mode mein dikhega */}
                        {isRegisterMode && (
                            <div className="mb-3">
                                <label className="form-label fw-semibold">Full Name</label>
                                <input
                                    type="text"
                                    className="form-control"
                                    placeholder="e.g. Aditya Madhavi"
                                    value={name}
                                    onChange={(e) => setName(e.target.value)}
                                    required
                                />
                            </div>
                        )}

                        <div className="mb-3">
                            <label className="form-label fw-semibold">Email Address</label>
                            <input
                                type="email"
                                className="form-control"
                                placeholder="aditya@taskflow.com"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                required
                            />
                        </div>

                        <div className="mb-3">
                            <label className="form-label fw-semibold">Password</label>
                            <input
                                type="password"
                                className="form-control"
                                placeholder="••••••••"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                            />
                        </div>

                        <button type="submit" className="btn btn-primary w-100 fw-bold" disabled={loading}>
                            {loading ? 'Please wait...' : isRegisterMode ? 'Register' : 'Login'}
                        </button>
                    </form>

                    {/* Mode Toggle Link */}
                    <div className="text-center mt-3">
                        <button
                            type="button"
                            className="btn btn-link btn-sm text-decoration-none"
                            onClick={() => {
                                setIsRegisterMode(!isRegisterMode);
                                setFeedback({ type: '', text: '' });
                            }}
                        >
                            {isRegisterMode
                                ? 'Already have an account? Login here'
                                : "Don't have an account? Register here"}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}
