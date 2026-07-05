import React, { useState, useEffect } from 'react';
import { FiX, FiPlus } from 'react-icons/fi';
import { categoryApi } from '../api/categoryApi';
import './TaskModal.css';

const TaskModal = ({ isOpen, onClose, onSubmit, task, categories, onCategoryCreated }) => {
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    priority: 'MEDIUM',
    dueDate: '',
    categoryId: '',
    tags: []
  });
  const [tagsInput, setTagsInput] = useState('');

  useEffect(() => {
    if (task) {
      setFormData({
        title: task.title || '',
        description: task.description || '',
        priority: task.priority || 'MEDIUM',
        dueDate: task.dueDate ? task.dueDate.substring(0, 16) : '',
        categoryId: task.categoryId || '',
        tags: task.tags || []
      });
      setTagsInput(task.tags ? task.tags.join(', ') : '');
    } else {
      setFormData({
        title: '',
        description: '',
        priority: 'MEDIUM',
        dueDate: '',
        categoryId: '',
        tags: []
      });
      setTagsInput('');
    }
  }, [task, isOpen]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleTagsChange = (e) => {
    setTagsInput(e.target.value);
    const tagsArray = e.target.value.split(',').map(tag => tag.trim()).filter(tag => tag !== '');
    setFormData(prev => ({ ...prev, tags: tagsArray }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const payload = {
      ...formData,
      categoryId: formData.categoryId ? parseInt(formData.categoryId) : null,
      dueDate: formData.dueDate ? new Date(formData.dueDate).toISOString() : null
    };
    onSubmit(payload);
  };

  const handleCreateCategory = async () => {
    const name = window.prompt('Enter new category name:');
    if (name && name.trim()) {
      try {
        const res = await categoryApi.create({ name: name.trim(), colorCode: '#3b82f6' });
        if (res.success && onCategoryCreated) {
          await onCategoryCreated(); // Refresh categories
          setFormData(prev => ({ ...prev, categoryId: res.data.id })); // Auto-select the new category
        }
      } catch (err) {
        alert(err.response?.data?.message || 'Failed to create category');
      }
    }
  };

  if (!isOpen) return null;

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="glass-card modal-content" onClick={e => e.stopPropagation()}>
        <div className="modal-header">
          <h2 className="text-gradient">{task ? 'Edit Task' : 'New Task'}</h2>
          <button className="btn-close" onClick={onClose}>
            <FiX size={24} />
          </button>
        </div>

        <form className="modal-form" onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Title <span style={{color: 'var(--danger-color)'}}>*</span></label>
            <input
              type="text"
              name="title"
              className="input-field"
              value={formData.title}
              onChange={handleChange}
              placeholder="What needs to be done?"
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">Description</label>
            <textarea
              name="description"
              className="input-field"
              value={formData.description}
              onChange={handleChange}
              placeholder="Add details..."
            />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Priority</label>
              <select name="priority" className="input-field" value={formData.priority} onChange={handleChange}>
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
                <option value="URGENT">Urgent</option>
              </select>
            </div>
            
            <div className="form-group">
              <label className="form-label" style={{ display: 'flex', justifyContent: 'space-between' }}>
                Category
                <button type="button" onClick={handleCreateCategory} style={{ color: 'var(--primary-color)', fontSize: '0.8rem', display: 'flex', alignItems: 'center', gap: '2px' }}>
                  <FiPlus /> Add
                </button>
              </label>
              <select name="categoryId" className="input-field" value={formData.categoryId} onChange={handleChange}>
                <option value="">No Category</option>
                {categories.map(c => (
                  <option key={c.id} value={c.id}>{c.name}</option>
                ))}
              </select>
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Due Date</label>
            <input
              type="datetime-local"
              name="dueDate"
              className="input-field"
              value={formData.dueDate}
              onChange={handleChange}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Tags (comma separated)</label>
            <input
              type="text"
              className="input-field"
              value={tagsInput}
              onChange={handleTagsChange}
              placeholder="e.g. frontend, urgent, bug"
            />
          </div>

          <div className="modal-footer">
            <button type="button" className="btn-secondary" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn-primary">
              {task ? 'Update Task' : 'Create Task'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default TaskModal;
