import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import PortalSelection from '../pages/PortalSelection';
import ProviderLogin from '../pages/provider/ProviderLogin';
import ProviderRegistration from '../pages/provider/ProviderRegistration';
import ProviderDashboard from '../pages/provider/ProviderDashboard';
import ProviderPatients from '../pages/provider/ProviderPatients';
import ProviderAppointments from '../pages/provider/ProviderAppointments';
import ProviderAvailability from '../pages/provider/ProviderAvailability';
import ProviderReports from '../pages/provider/ProviderReports';
import ProviderSettings from '../pages/provider/ProviderSettings';
import PatientLogin from '../pages/patient/PatientLogin';
import PatientRegistration from '../pages/patient/PatientRegistration';
import PatientDashboard from '../pages/patient/PatientDashboard';
import Dashboard from '../pages/Dashboard';
import Patients from '../pages/Patients';
import Appointments from '../pages/Appointments';
import Reports from '../pages/Reports';
import Settings from '../pages/Settings';

const AppRoutes: React.FC = () => {
  return (
    <Routes>
      {/* Portal Selection */}
      <Route path="/" element={<PortalSelection />} />
      
      {/* Provider Routes */}
      <Route path="/provider/login" element={<ProviderLogin />} />
      <Route path="/provider/register" element={<ProviderRegistration />} />
      <Route path="/provider/dashboard" element={<ProviderDashboard />} />
      <Route path="/provider/patients" element={<ProviderPatients />} />
      <Route path="/provider/appointments" element={<ProviderAppointments />} />
      <Route path="/provider/availability" element={<ProviderAvailability />} />
      <Route path="/provider/reports" element={<ProviderReports />} />
      <Route path="/provider/settings" element={<ProviderSettings />} />
      
      {/* Patient Routes */}
      <Route path="/patient/login" element={<PatientLogin />} />
      <Route path="/patient/register" element={<PatientRegistration />} />
      <Route path="/patient/dashboard" element={<PatientDashboard />} />
      <Route path="/patient/appointments" element={<div>Patient Appointments - Coming Soon</div>} />
      <Route path="/patient/records" element={<div>Patient Medical Records - Coming Soon</div>} />
      <Route path="/patient/messages" element={<div>Patient Messages - Coming Soon</div>} />
      <Route path="/patient/profile" element={<div>Patient Profile - Coming Soon</div>} />
      
      {/* Legacy routes (redirect to portal selection) */}
      <Route path="/login" element={<Navigate to="/" replace />} />
      <Route path="/dashboard" element={<Navigate to="/" replace />} />
      <Route path="/patients" element={<Navigate to="/" replace />} />
      <Route path="/appointments" element={<Navigate to="/" replace />} />
      <Route path="/reports" element={<Navigate to="/" replace />} />
      <Route path="/settings" element={<Navigate to="/" replace />} />
      
      {/* Catch all */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
};

export default AppRoutes; 