import React from 'react';
import { format, isPast, parseISO } from 'date-fns';
import { FiEdit2, FiTrash2, FiClock } from 'react-icons/fi';
import './TaskCard.css';

const TaskCard = ({ task, onToggle, onEdit, onDelete }) => {
  const isCompleted = task.status === 'COMPLETED';
  const dueDate = task.dueDate ? parseISO(task.dueDate) : null;
  const isOverdue = dueDate && isPast(dueDate) && !isCompleted;

  const getPriorityBadgeClass = (priority) => {
    switch (priority) {
      case 'URGENT': return 'badge-urgent';
      case 'HIGH': return 'badge-high';
      case 'MEDIUM': return 'badge-medium';
      case 'LOW': return 'badge-low';
      default: return 'badge-medium';
    }
  };

  return (
    <div className={`glass-card task-card ${isCompleted ? 'completed' : ''}`}>
      <div className="task-header">
        <div className="checkbox-wrapper">
          <input
            type="checkbox"
            className="custom-checkbox"
            checked={isCompleted}
            onChange={() => onToggle(task.id)}
          />
        </div>
        <div className="task-title-wrapper">
          <h3 className="task-title">{task.title}</h3>
          {task.description && <p className="task-desc">{task.description}</p>}
        </div>
      </div>

      <div className="task-meta">
        <span className={`badge ${getPriorityBadgeClass(task.priority)}`}>
          {task.priority}
        </span>
        
        {task.categoryName && (
          <span className="badge" style={{ backgroundColor: 'rgba(255,255,255,0.1)', color: 'white', border: '1px solid rgba(255,255,255,0.2)' }}>
            {task.categoryName}
          </span>
        )}

        {dueDate && (
          <span className={`task-date ${isOverdue ? 'overdue' : ''}`}>
            <FiClock /> {format(dueDate, 'MMM dd, yyyy HH:mm')}
          </span>
        )}
      </div>

      {task.tags && task.tags.length > 0 && (
        <div className="task-tags">
          {task.tags.map((tag, idx) => (
            <span key={idx} className="tag">#{tag}</span>
          ))}
        </div>
      )}

      <div className="task-actions">
        <button className="btn-icon btn-edit" onClick={() => onEdit(task)} title="Edit Task">
          <FiEdit2 size={18} />
        </button>
        <button className="btn-icon btn-delete" onClick={() => onDelete(task.id)} title="Delete Task">
          <FiTrash2 size={18} />
        </button>
      </div>
    </div>
  );
};

export default TaskCard;
