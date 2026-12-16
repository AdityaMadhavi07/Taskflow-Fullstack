import { useState } from 'react';
import api from '../services/api';

// 'onAgentAction' callback tab chalega jab AI Agent database mein koi naya task banayega
export default function AiChatWidget({ onAgentAction }) {
    const [isOpen, setIsOpen] = useState(false); // Chat window open/close toggle
    const [input, setInput] = useState('');      // User ka typed prompt
    const [sending, setSending] = useState(false);

    // Chat history array (default welcome message ke saath)
    const [messages, setMessages] = useState([
        {
            sender: 'ai',
            text: "Hi! Main TaskFlow AI Agent hoon. Try karein:\n• 'create task: Setup CI/CD'\n• 'summary'",
        },
    ]);

    // Message bhejne ka handler (Calls POST /api/ai/chat)
    const handleSend = async (e) => {
        e.preventDefault();
        if (!input.trim()) return;

        const userPrompt = input;
        // 1. User ka message turant chat window mein add karein
        setMessages((prev) => [...prev, { sender: 'user', text: userPrompt }]);
        setInput('');
        setSending(true);

        try {
            // 2. Backend ke protected /api/ai/chat endpoint par prompt bhejein (JWT header auto-attached)
            const response = await api.post('/ai/chat', { prompt: userPrompt });

            // 3. AI Agent ka reply chat history mein add karein
            setMessages((prev) => [...prev, { sender: 'ai', text: response.data.reply }]);

            // 4. AGENTIC SYNC: Agar AI ne database mein task create kiya hai, toh main dashboard table refresh karein!
            if (response.data.actionTaken === 'TASK_CREATED' && onAgentAction) {
                onAgentAction();
            }
        } catch (error) {
            setMessages((prev) => [
                ...prev,
                { sender: 'ai', text: '⚠️ Error: AI Agent se connect nahi ho paya.' },
            ]);
        } finally {
            setSending(false);
        }
    };

    return (
        // Fixed positioning: Screen ke bottom-right corner mein hamesha dikhega
        <div style={{ position: 'fixed', bottom: '20px', right: '20px', zIndex: 1050 }}>
            {/* Agar chat window open hai toh Chat Card dikhayein */}
            {isOpen ? (
                <div className="card shadow-lg border-primary" style={{ width: '340px' }}>
                    <div className="card-header bg-primary text-white d-flex justify-content-between align-items-center">
                        <span className="fw-bold">🤖 TaskFlow AI Agent</span>
                        <button
                            className="btn btn-sm btn-light py-0 px-2"
                            onClick={() => setIsOpen(false)}
                        >
                            ✕
                        </button>
                    </div>

                    {/* Chat Messages Scrollable Area */}
                    <div
                        className="card-body p-3 bg-light"
                        style={{ height: '280px', overflowY: 'auto', whiteSpace: 'pre-line' }}
                    >
                        {messages.map((msg, idx) => (
                            <div
                                key={idx}
                                className={`d-flex mb-2 ${msg.sender === 'user' ? 'justify-content-end' : 'justify-content-start'
                                    }`}
                            >
                                <div
                                    className={`p-2 rounded small ${msg.sender === 'user'
                                            ? 'bg-primary text-white'
                                            : 'bg-white border text-dark shadow-sm'
                                        }`}
                                    style={{ maxWidth: '85%' }}
                                >
                                    {msg.text}
                                </div>
                            </div>
                        ))}
                        {sending && <div className="text-muted small">Agent is thinking...</div>}
                    </div>

                    {/* Chat Input Form */}
                    <form onSubmit={handleSend} className="card-footer p-2 bg-white d-flex gap-1">
                        <input
                            type="text"
                            className="form-control form-control-sm"
                            placeholder="Ask AI or 'create task: ...'"
                            value={input}
                            onChange={(e) => setInput(e.target.value)}
                        />
                        <button type="submit" className="btn btn-primary btn-sm" disabled={sending}>
                            Send
                        </button>
                    </form>
                </div>
            ) : (
                /* Jab chat band ho toh ek floating button dikhayein */
                <button
                    className="btn btn-primary btn-lg rounded-pill shadow"
                    onClick={() => setIsOpen(true)}
                >
                    🤖 Ask AI Agent
                </button>
            )}
        </div>
    );
}
