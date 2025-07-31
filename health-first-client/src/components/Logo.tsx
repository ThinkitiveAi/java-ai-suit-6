import React from 'react';

interface LogoProps {
  className?: string;
}

const Logo: React.FC<LogoProps> = ({ className = '' }) => {
  return (
    <div className={`navbar-logo ${className}`}>
      <div className="logo-icon">
        <span>HF</span>
      </div>
      <span className="logo-text">Health First</span>
    </div>
  );
};

export default Logo; 