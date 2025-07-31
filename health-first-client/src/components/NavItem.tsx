import React from 'react';
import { NavLink } from 'react-router-dom';

interface NavItemProps {
  to: string;
  children: React.ReactNode;
  className?: string;
  onClick?: () => void;
}

const NavItem: React.FC<NavItemProps> = ({ to, children, className = '', onClick }) => {
  return (
    <NavLink
      to={to}
      className={({ isActive }) =>
        `nav-link ${className} ${isActive ? 'active' : ''}`
      }
      onClick={onClick}
    >
      {children}
    </NavLink>
  );
};

export default NavItem; 