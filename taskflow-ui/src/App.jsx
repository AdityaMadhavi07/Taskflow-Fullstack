import { useState, useEffect } from 'react';
import api from './services/api';
import CreateForms from './components/CreateForms';
import AuthForm from './components/AuthForm';       // New: Login/Register screen
import AiChatWidget from './components/AiChatWidget'; // New: Floating AI Chatbot

export default function App() {
  // Check karein ki localStorage mein pehle se JWT token save hai ya nahi
  const [token, setToken] = useState(localStorage.getItem('token'));

  const [users, setUsers] = useState([]);
  const [tasks, setTasks] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(false);

  const fetchUsers = async () => {
    try {
      const response = await api.get('/users');
      setUsers(response.data);
    } catch (error) {
      // Agar token expire ho gaya (401/403), toh user ko auto-logout kar dein
      if (error.response?.status === 401 || error.response?.status === 403) {
        handleLogout();
      }
    }
  };

  const fetchTasks = async (pageNumber = page) => {
    setLoading(true);
    try {
      const response = await api.get(`/tasks?page=${pageNumber}&size=5&sortBy=createdAt&sortDir=desc`);
      setTasks(response.data.content);
      setTotalPages(response.data.totalPages);
    } catch (error) {
      console.error('Error fetching tasks:', error);
    } finally {
      setLoading(false);
    }
  };

  // Sirf tabhi data fetch karein jab user logged-in ('token' present) ho
  useEffect(() => {
    if (token) {
      fetchUsers();
      fetchTasks(page);
    }
  }, [page, token]);

  const handleRecordCreated = () => {
    fetchUsers();
    fetchTasks(page);
  };

  // LOGOUT HANDLER: localStorage clear karke Login screen par wapas bhej dega
  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userName');
    localStorage.removeItem('userRole');
    setToken(null);
  };

  // AGAR TOKEN NAHI HAI: Toh Dashboard ke bajaye sirf Login/Register screen dikhayein
  if (!token) {
    return <AuthForm onLoginSuccess={(newToken) => setToken(newToken)} />;
  }

  // ... (handleStatusChange, handleDeleteTask, aur getStatusBadge bilkul pehle jaise hi rahenge) ...
  const handleStatusChange = async (taskId, newStatus) => {
    try {
      await api.patch(`/tasks/${taskId}/status?status=${newStatus}`);
      fetchTasks(page);
    } catch (error) {
      alert('Failed to update status');
    }
  };

  const handleDeleteTask = async (taskId) => {
    if (!window.confirm(`Delete Task ID ${taskId}?`)) return;
    try {
      await api.delete(`/tasks/${taskId}`);
      fetchTasks(page);
    } catch (error) {
      alert('Failed to delete task');
    }
  };

  const getStatusBadge = (status) => {
    if (status === 'DONE') return 'bg-success';
    if (status === 'IN_PROGRESS') return 'bg-warning text-dark';
    return 'bg-secondary';
  };

  return (
    <div className="container py-4">
      {/* HEADER WITH LOGGED-IN USER NAME & LOGOUT BUTTON */}
      <div className="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
        <h2 className="fw-bold text-primary m-0">TaskFlow AI — Workspace</h2>
        <div className="d-flex align-items-center gap-3">
          <span className="text-muted small">
            Welcome, <strong>{localStorage.getItem('userName')}</strong>
          </span>
          <button className="btn btn-outline-danger btn-sm" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </div>

      <CreateForms users={users} onRecordCreated={handleRecordCreated} isSignedIn={Boolean(token)} />

      {/* TASKS TABLE (Same as Stage 5C) */}
      <div className="card shadow-sm">
        <div className="card-header bg-white d-flex justify-content-between align-items-center">
          <h5 className="mb-0 fw-bold">All Tasks (Paginated)</h5>
          <span className="text-muted small">Page {page + 1} of {totalPages === 0 ? 1 : totalPages}</span>
        </div>

        <div className="card-body p-0">
          {loading ? (
            <div className="text-center p-4">Loading tasks...</div>
          ) : tasks.length === 0 ? (
            <div className="text-center p-4 text-muted">No tasks found. Create one above or ask the AI Agent!</div>
          ) : (
            <div className="table-responsive">
              <table className="table table-hover align-middle mb-0">
                <thead className="table-light">
                  <tr>
                    <th>ID</th>
                    <th>Title</th>
                    <th>Description</th>
                    <th>Assigned User</th>
                    <th>Status</th>
                    <th>Change Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {tasks.map((task) => (
                    <tr key={task.id}>
                      <td className="fw-bold">#{task.id}</td>
                      <td>{task.title}</td>
                      <td className="text-muted small">{task.description || '-'}</td>
                      <td>
                        <span className="badge bg-light text-dark border">
                          {task.userName} (ID: {task.userId})
                        </span>
                      </td>
                      <td>
                        <span className={`badge ${getStatusBadge(task.status)}`}>{task.status}</span>
                      </td>
                      <td>
                        <select
                          className="form-select form-select-sm"
                          style={{ width: '140px' }}
                          value={task.status}
                          onChange={(e) => handleStatusChange(task.id, e.target.value)}
                        >
                          <option value="TODO">TODO</option>
                          <option value="IN_PROGRESS">IN_PROGRESS</option>
                          <option value="DONE">DONE</option>
                        </select>
                      </td>
                      <td>
                        <button className="btn btn-outline-danger btn-sm" onClick={() => handleDeleteTask(task.id)}>
                          Delete
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        <div className="card-footer bg-white d-flex justify-content-between align-items-center">
          <button className="btn btn-outline-primary btn-sm" disabled={page === 0} onClick={() => setPage((p) => p - 1)}>
            &larr; Previous
          </button>
          <span className="small text-muted">Showing 5 tasks per page</span>
          <button className="btn btn-outline-primary btn-sm" disabled={page + 1 >= totalPages} onClick={() => setPage((p) => p + 1)}>
            Next &rarr;
          </button>
        </div>
      </div>

      {/* FLOATING AI CHATBOT WIDGET */}
      <AiChatWidget onAgentAction={handleRecordCreated} />
    </div>
  );
}
