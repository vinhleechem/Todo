import React from 'react';
import { FiChevronLeft, FiChevronRight } from 'react-icons/fi';
import './Pagination.css';

const Pagination = ({ pageNumber, totalPages, totalElements, onPageChange }) => {
  if (totalPages <= 1) return null;

  return (
    <div className="pagination">
      <button 
        className="btn-page" 
        disabled={pageNumber === 0} 
        onClick={() => onPageChange(pageNumber - 1)}
      >
        <FiChevronLeft size={18} /> Prev
      </button>
      
      <div className="page-info">
        Page <span>{pageNumber + 1}</span> of <span>{totalPages}</span>
        <div style={{fontSize: '0.75rem', marginTop: '4px', textAlign: 'center'}}>
          ({totalElements} tasks)
        </div>
      </div>
      
      <button 
        className="btn-page" 
        disabled={pageNumber >= totalPages - 1} 
        onClick={() => onPageChange(pageNumber + 1)}
      >
        Next <FiChevronRight size={18} />
      </button>
    </div>
  );
};

export default Pagination;
