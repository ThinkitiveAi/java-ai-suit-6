import React from 'react';
import './PatientDashboard.css';

const PatientDashboard: React.FC = () => {
  // Mock data for patient dashboard
  const patientData = {
    name: 'John Smith',
    age: 35,
    bloodType: 'O+',
    lastVisit: '2024-01-15',
    nextAppointment: '2024-02-20',
    primaryDoctor: 'Dr. Sarah Johnson',
    emergencyContact: 'Mary Smith (Wife) - (555) 123-4567'
  };

  const upcomingAppointments = [
    {
      id: 1,
      date: '2024-02-20',
      time: '10:00 AM',
      type: 'Annual Checkup',
      doctor: 'Dr. Sarah Johnson',
      location: 'Main Clinic'
    },
    {
      id: 2,
      date: '2024-02-28',
      time: '2:30 PM',
      type: 'Blood Test',
      doctor: 'Dr. Michael Chen',
      location: 'Lab Center'
    }
  ];

  const recentVisits = [
    {
      id: 1,
      date: '2024-01-15',
      type: 'Follow-up Visit',
      doctor: 'Dr. Sarah Johnson',
      diagnosis: 'Hypertension - Controlled',
      prescription: 'Lisinopril 10mg daily'
    },
    {
      id: 2,
      date: '2023-12-10',
      type: 'Annual Physical',
      doctor: 'Dr. Sarah Johnson',
      diagnosis: 'Healthy',
      prescription: 'None'
    }
  ];

  const healthMetrics = [
    { label: 'Blood Pressure', value: '120/80', status: 'Normal' },
    { label: 'Heart Rate', value: '72 bpm', status: 'Normal' },
    { label: 'Weight', value: '165 lbs', status: 'Normal' },
    { label: 'Temperature', value: '98.6°F', status: 'Normal' }
  ];

  const medications = [
    { name: 'Lisinopril', dosage: '10mg', frequency: 'Daily', time: 'Morning' },
    { name: 'Vitamin D', dosage: '1000 IU', frequency: 'Daily', time: 'Morning' }
  ];

  return (
    <div className="patient-dashboard">
      <div className="dashboard-header">
        <div className="header-content">
          <h1>Welcome back, {patientData.name}!</h1>
          <p>Here's your health overview</p>
        </div>
        <div className="header-actions">
          <button className="btn-primary">Book Appointment</button>
          <button className="btn-secondary">View Medical Records</button>
        </div>
      </div>

      <div className="dashboard-content">
        {/* Quick Stats */}
        <div className="stats-grid">
          <div className="stat-card">
            <div className="stat-content">
              <div className="stat-title">Next Appointment</div>
              <div className="stat-value">{patientData.nextAppointment}</div>
              <div className="stat-subtitle">Dr. Sarah Johnson</div>
            </div>
            <div className="stat-icon">📅</div>
          </div>

          <div className="stat-card">
            <div className="stat-content">
              <div className="stat-title">Last Visit</div>
              <div className="stat-value">{patientData.lastVisit}</div>
              <div className="stat-subtitle">Follow-up Visit</div>
            </div>
            <div className="stat-icon">🏥</div>
          </div>

          <div className="stat-card">
            <div className="stat-content">
              <div className="stat-title">Blood Type</div>
              <div className="stat-value">{patientData.bloodType}</div>
              <div className="stat-subtitle">Emergency Info</div>
            </div>
            <div className="stat-icon">🩸</div>
          </div>

          <div className="stat-card">
            <div className="stat-content">
              <div className="stat-title">Active Medications</div>
              <div className="stat-value">{medications.length}</div>
              <div className="stat-subtitle">Current Prescriptions</div>
            </div>
            <div className="stat-icon">💊</div>
          </div>
        </div>

        <div className="dashboard-sections">
          {/* Health Metrics */}
          <div className="dashboard-section">
            <div className="section-header">
              <h2>Health Metrics</h2>
              <button className="btn-text">View All</button>
            </div>
            <div className="metrics-grid">
              {healthMetrics.map((metric, index) => (
                <div key={index} className="metric-card">
                  <div className="metric-label">{metric.label}</div>
                  <div className="metric-value">{metric.value}</div>
                  <div className={`metric-status status-${metric.status.toLowerCase()}`}>
                    {metric.status}
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Upcoming Appointments */}
          <div className="dashboard-section">
            <div className="section-header">
              <h2>Upcoming Appointments</h2>
              <button className="btn-text">View All</button>
            </div>
            <div className="appointments-list">
              {upcomingAppointments.map((appointment) => (
                <div key={appointment.id} className="appointment-card">
                  <div className="appointment-date">
                    <div className="date">{appointment.date}</div>
                    <div className="time">{appointment.time}</div>
                  </div>
                  <div className="appointment-details">
                    <div className="appointment-type">{appointment.type}</div>
                    <div className="appointment-doctor">{appointment.doctor}</div>
                    <div className="appointment-location">{appointment.location}</div>
                  </div>
                  <div className="appointment-actions">
                    <button className="btn-small">Reschedule</button>
                    <button className="btn-small btn-outline">Cancel</button>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Recent Visits */}
          <div className="dashboard-section">
            <div className="section-header">
              <h2>Recent Visits</h2>
              <button className="btn-text">View All</button>
            </div>
            <div className="visits-list">
              {recentVisits.map((visit) => (
                <div key={visit.id} className="visit-card">
                  <div className="visit-header">
                    <div className="visit-date">{visit.date}</div>
                    <div className="visit-type">{visit.type}</div>
                  </div>
                  <div className="visit-details">
                    <div className="visit-doctor">Dr. {visit.doctor}</div>
                    <div className="visit-diagnosis">
                      <strong>Diagnosis:</strong> {visit.diagnosis}
                    </div>
                    <div className="visit-prescription">
                      <strong>Prescription:</strong> {visit.prescription}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Current Medications */}
          <div className="dashboard-section">
            <div className="section-header">
              <h2>Current Medications</h2>
              <button className="btn-text">View All</button>
            </div>
            <div className="medications-list">
              {medications.map((med, index) => (
                <div key={index} className="medication-card">
                  <div className="medication-info">
                    <div className="medication-name">{med.name}</div>
                    <div className="medication-details">
                      {med.dosage} • {med.frequency} • {med.time}
                    </div>
                  </div>
                  <div className="medication-status">
                    <span className="status-active">Active</span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PatientDashboard; 