import React from 'react';
import { FiSearch, FiPlus } from 'react-icons/fi';
import './FilterBar.css';

const FilterBar = ({ filters, onFilterChange, onNewTask }) => {
  const handleChange = (e) => {
    onFilterChange(e.target.name, e.target.value);
  };

  return (
    <div className="glass-card filter-bar">
      <div className="search-wrapper">
        <FiSearch className="search-icon" size={20} />
        <input
          type="text"
          name="keyword"
          className="input-field search-input"
          placeholder="Search tasks..."
          value={filters.keyword}
          onChange={handleChange}
        />
      </div>

      <div className="filter-group">
        <select
          name="status"
          className="input-field filter-select"
          value={filters.status}
          onChange={handleChange}
        >
          <option value="">All Status</option>
          <option value="PENDING">Pending</option>
          <option value="IN_PROGRESS">In Progress</option>
          <option value="COMPLETED">Completed</option>
        </select>

        <select
          name="priority"
          className="input-field filter-select"
          value={filters.priority}
          onChange={handleChange}
        >
          <option value="">All Priorities</option>
          <option value="LOW">Low</option>
          <option value="MEDIUM">Medium</option>
          <option value="HIGH">High</option>
          <option value="URGENT">Urgent</option>
        </select>

        <button className="btn-primary btn-new-task" onClick={onNewTask}>
          <FiPlus size={20} /> New Task
        </button>
      </div>
    </div>
  );
};

export default FilterBar;
