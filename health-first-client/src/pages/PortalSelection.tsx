import React from 'react';
import { useNavigate } from 'react-router-dom';
import './PortalSelection.css';

const PortalSelection: React.FC = () => {
  const navigate = useNavigate();

  const handlePortalSelect = (portalType: 'provider' | 'patient') => {
    navigate(`/${portalType}/login`);
  };

  const handleProviderRegister = () => {
    navigate('/provider/register');
  };

  const handlePatientRegister = () => {
    navigate('/patient/register');
  };

  return (
    <div className="portal-selection-container">
      <div className="portal-selection-card">
        <div className="portal-header">
          <div className="logo-section">
            <div className="logo-icon">
              <span>HF</span>
            </div>
            <h1 className="portal-title">Health First</h1>
          </div>
          <p className="portal-subtitle">Choose your portal to continue</p>
        </div>

        <div className="portal-options">
          <div 
            className="portal-option provider-portal"
            onClick={() => handlePortalSelect('provider')}
          >
            <div className="portal-icon">
              <svg width="48" height="48" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                <path d="M2 17L12 22L22 17" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                <path d="M2 12L12 17L22 12" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
              </svg>
            </div>
            <h3>Provider Portal</h3>
            <p>For doctors, nurses, and healthcare staff</p>
            <div className="portal-features">
              <span>• Patient Management</span>
              <span>• Appointment Scheduling</span>
              <span>• Medical Records</span>
              <span>• Reports & Analytics</span>
            </div>
            <div className="portal-actions">
              <button 
                className="portal-action-btn primary"
                onClick={(e) => {
                  e.stopPropagation();
                  handlePortalSelect('provider');
                }}
              >
                Sign In
              </button>
              <button 
                className="portal-action-btn secondary"
                onClick={(e) => {
                  e.stopPropagation();
                  handleProviderRegister();
                }}
              >
                Create Account
              </button>
            </div>
          </div>

          <div 
            className="portal-option patient-portal"
            onClick={() => handlePortalSelect('patient')}
          >
            <div className="portal-icon">
              <svg width="48" height="48" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                <circle cx="12" cy="7" r="4" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
              </svg>
            </div>
            <h3>Patient Portal</h3>
            <p>For patients to access their health information</p>
            <div className="portal-features">
              <span>• View Medical Records</span>
              <span>• Book Appointments</span>
              <span>• Message Providers</span>
              <span>• Health History</span>
            </div>
            <div className="portal-actions">
              <button 
                className="portal-action-btn primary"
                onClick={(e) => {
                  e.stopPropagation();
                  handlePortalSelect('patient');
                }}
              >
                Sign In
              </button>
              <button 
                className="portal-action-btn secondary"
                onClick={(e) => {
                  e.stopPropagation();
                  handlePatientRegister();
                }}
              >
                Create Account
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PortalSelection; 