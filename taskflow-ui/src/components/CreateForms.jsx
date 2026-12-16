
import { useState } from 'react';
import api from '../services/api';

// 'users' list and 'onRecordCreated' callback function are in taken in form of Props of parent (App.jsx)
export default function CreateForms({ users, onRecordCreated, isSignedIn }) {

    // user from state 
    const [name, setName] = useState('');   // to store the username
    const [email, setEmail] = useState('');  // to store email of user

    const [password, setPassword] = useState('');

    // task from state 
    const [title, setTitle] = useState('');  // task-title
    const [description, setDescription] = useState('');   //task-detail
    const [status, setStatus] = useState('TODO');    // default  status- TODO
    const [selectedUserId, setSelectedUserId] = useState('')      // userID chosen from DropDown


    // feedback message from state
    const [message, setMessage] = useState({ type: '', text: '' });   //success for green-red banner

    // 1. handler - to create new User 
    const handleCreateUser = async (e) => {
        e.preventDefault();
        setMessage({ type: '', text: '' });

        try {
            await api.post('/auth/register', { name, email, password });

            setMessage({
                type: 'success',
                text: isSignedIn ? 'User created successfully!' : 'User created successfully! Sign in to view users and tasks.',
            });

            setName('');
            setEmail('');
            setPassword('');

            onRecordCreated();
        } catch (error) {
            const errMsg =
                error.response?.data?.message ||
                error.message ||
                'Failed to create user';

            setMessage({ type: 'danger', text: errMsg });
        }
    };


    // 2. handler - to create new task 

    const handleCreateTask = async (e) => {
        e.preventDefault();     // stops page reload
        setMessage({ type: '', text: '' });

        // check if user is selected from the dropdown
        if (!selectedUserId) {
            setMessage({
                type: 'danger', text: 'please select a user before creating a Task!'
            });
            return;
        }

        try {
            // send data to POST /api/tasks endpoint in TaskRequestDTO format 
            await api.post('/tasks', {
                title,
                description,
                status,
                userId: Number(selectedUserId),
            });

            setMessage({
                type: 'success', text: 'Task added Successfully!'
            });

            // reset the Task form
            setTitle('');
            setDescription('');
            setStatus('TODO');

            // notify Parent so the Task table refreshes
            onRecordCreated();

        } catch (error) {

            const errMsg = error.response?.data?.message || error.response?.data?.title || 'Failed to create Task';

            setMessage({ type: 'danger', text: errMsg });
        }
    };



    // return();
    return (
        <div className="mb-4">
            {/* Agar koi Success ya Error message hai toh Bootstrap Alert dikhayein */}
            {message.text && (
                <div className={`alert alert-${message.type} alert-dismissible fade show`} role="alert">
                    {message.text}
                </div>
            )}

            <div className="row g-4">
                {/* LEFT COLUMN: CREATE USER FORM */}
                <div className="col-md-5">
                    <div className="card shadow-sm h-100">
                        <div className="card-header bg-primary text-white fw-bold">1. Create New User</div>
                        <div className="card-body">
                            <form onSubmit={handleCreateUser}>
                                <div className="mb-3">
                                    <label className="form-label">Full Name</label>
                                    <input
                                        type="text"
                                        className="form-control"
                                        placeholder="e.g. Aditya Madhavi"
                                        value={name}
                                        onChange={(e) => setName(e.target.value)} // Har keystroke par state update hogi
                                        required
                                    />
                                </div>
                                <div className="mb-3">
                                    <label className="form-label">Email Address</label>
                                    <input
                                        type="email"
                                        className="form-control"
                                        placeholder="e.g. aditya@taskflow.com"
                                        value={email}
                                        onChange={(e) => setEmail(e.target.value)}
                                        required
                                    />
                                </div>
                                <div className="mb-3">
                                    <label className="form-label">Password</label>
                                    <input
                                        type="password"
                                        className="form-control"
                                        value={password}
                                        onChange={(e) => setPassword(e.target.value)}
                                        required
                                    />
                                </div>
                                <button type="submit" className="btn btn-primary w-100">Add User</button>
                            </form>
                        </div>
                    </div>
                </div>

                {/* RIGHT COLUMN: CREATE TASK FORM */}
                <div className="col-md-7">
                    <div className="card shadow-sm h-100">
                        <div className="card-header bg-dark text-white fw-bold">2. Assign New Task</div>
                        <div className="card-body">
                            <form onSubmit={handleCreateTask}>
                                <div className="row">
                                    <div className="col-md-6 mb-3">
                                        <label className="form-label">Task Title</label>
                                        <input
                                            type="text"
                                            className="form-control"
                                            placeholder="e.g. Setup Docker"
                                            value={title}
                                            onChange={(e) => setTitle(e.target.value)}
                                            required
                                        />
                                    </div>
                                    <div className="col-md-6 mb-3">
                                        <label className="form-label">Assign To (User)</label>
                                        {/* Backend se aaye hue users ko dropdown mein dynamically render kar rahe hain */}
                                        <select
                                            className="form-select"
                                            value={selectedUserId}
                                            onChange={(e) => setSelectedUserId(e.target.value)}
                                            required
                                        >
                                            <option value="">-- Select User --</option>
                                            {users.map((u) => (
                                                <option key={u.id} value={u.id}>
                                                    {u.name} (ID: {u.id})
                                                </option>
                                            ))}
                                        </select>
                                    </div>
                                </div>

                                <div className="row">
                                    <div className="col-md-8 mb-3">
                                        <label className="form-label">Description</label>
                                        <input
                                            type="text"
                                            className="form-control"
                                            placeholder="Short task details..."
                                            value={description}
                                            onChange={(e) => setDescription(e.target.value)}
                                        />
                                    </div>
                                    <div className="col-md-4 mb-3">
                                        <label className="form-label">Initial Status</label>
                                        <select
                                            className="form-select"
                                            value={status}
                                            onChange={(e) => setStatus(e.target.value)}
                                        >
                                            <option value="TODO">TODO</option>
                                            <option value="IN_PROGRESS">IN_PROGRESS</option>
                                            <option value="DONE">DONE</option>
                                        </select>
                                    </div>
                                </div>

                                <button type="submit" className="btn btn-dark w-100" disabled={!isSignedIn}>Create Task</button>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );

}
