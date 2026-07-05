import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { FiLogOut, FiInbox } from 'react-icons/fi';
import { taskApi } from '../../api/taskApi';
import { categoryApi } from '../../api/categoryApi';
import TaskCard from '../../components/TaskCard';
import FilterBar from '../../components/FilterBar';
import Pagination from '../../components/Pagination';
import TaskModal from '../../components/TaskModal';
import './Dashboard.css';

const Dashboard = () => {
  const navigate = useNavigate();
  const username = localStorage.getItem('username') || 'User';

  const [tasks, setTasks] = useState([]);
  const [categories, setCategories] = useState([]);
  const [pageInfo, setPageInfo] = useState({ pageNumber: 0, totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(false);
  
  const [filters, setFilters] = useState({
    keyword: '',
    status: '',
    priority: '',
    page: 0,
    size: 9
  });

  const [modalOpen, setModalOpen] = useState(false);
  const [editingTask, setEditingTask] = useState(null);

  useEffect(() => {
    fetchCategories();
  }, []);

  useEffect(() => {
    fetchTasks();
  }, [filters]);

  const fetchCategories = async () => {
    try {
      const res = await categoryApi.getAll();
      if (res.success) setCategories(res.data);
    } catch (err) {
      console.error('Failed to fetch categories');
    }
  };

  const fetchTasks = async () => {
    setLoading(true);
    try {
      const params = {};
      if (filters.keyword) params.keyword = filters.keyword;
      if (filters.status) params.status = filters.status;
      if (filters.priority) params.priority = filters.priority;
      params.page = filters.page;
      params.size = filters.size;
      
      const res = await taskApi.getAll(params);
      if (res.success) {
        setTasks(res.data.content);
        setPageInfo({
          pageNumber: res.data.pageNumber,
          totalPages: res.data.totalPages,
          totalElements: res.data.totalElements
        });
      }
    } catch (err) {
      console.error('Failed to fetch tasks');
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (name, value) => {
    setFilters(prev => ({ ...prev, [name]: value, page: 0 })); // Reset page to 0 on filter change
  };

  const handlePageChange = (newPage) => {
    setFilters(prev => ({ ...prev, page: newPage }));
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    navigate('/login');
  };

  const handleToggleTask = async (id) => {
    try {
      await taskApi.toggleStatus(id);
      fetchTasks(); // Reload to get updated status and potentially move it
    } catch (err) {
      alert('Failed to update task status');
    }
  };

  const handleDeleteTask = async (id) => {
    if (window.confirm('Are you sure you want to delete this task?')) {
      try {
        await taskApi.delete(id);
        fetchTasks();
      } catch (err) {
        alert('Failed to delete task');
      }
    }
  };

  const handleOpenModal = (task = null) => {
    setEditingTask(task);
    setModalOpen(true);
  };

  const handleSubmitTask = async (payload) => {
    try {
      if (editingTask) {
        await taskApi.update(editingTask.id, payload);
      } else {
        await taskApi.create(payload);
      }
      setModalOpen(false);
      fetchTasks();
    } catch (err) {
      alert('Failed to save task');
    }
  };

  return (
    <div className="dashboard-container">
      <header className="glass-card dashboard-header">
        <div className="user-info">
          <div className="avatar">
            {username.charAt(0).toUpperCase()}
          </div>
          <div className="greeting">
            <h1>Hi, {username}</h1>
            <p>Let's manage your day efficiently</p>
          </div>
        </div>
        <button className="btn-logout" onClick={handleLogout}>
          <FiLogOut /> Logout
        </button>
      </header>

      <FilterBar 
        filters={filters} 
        onFilterChange={handleFilterChange} 
        onNewTask={() => handleOpenModal()} 
      />

      {loading ? (
        <div style={{ textAlign: 'center', marginTop: '3rem' }}>Loading tasks...</div>
      ) : tasks.length > 0 ? (
        <>
          <div className="tasks-grid">
            {tasks.map(task => (
              <TaskCard 
                key={task.id} 
                task={task} 
                onToggle={handleToggleTask}
                onEdit={handleOpenModal}
                onDelete={handleDeleteTask}
              />
            ))}
          </div>
          <Pagination 
            pageNumber={pageInfo.pageNumber}
            totalPages={pageInfo.totalPages}
            totalElements={pageInfo.totalElements}
            onPageChange={handlePageChange}
          />
        </>
      ) : (
        <div className="glass-card empty-state">
          <FiInbox size={48} color="var(--text-secondary)" />
          <p>No tasks found. Create a new one to get started!</p>
        </div>
      )}

      <TaskModal 
        isOpen={modalOpen} 
        onClose={() => setModalOpen(false)} 
        onSubmit={handleSubmitTask}
        task={editingTask}
        categories={categories}
        onCategoryCreated={fetchCategories}
      />
    </div>
  );
};

export default Dashboard;
