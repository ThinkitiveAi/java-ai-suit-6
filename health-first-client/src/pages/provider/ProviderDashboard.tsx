import React from 'react';
import './ProviderDashboard.css';

const ProviderDashboard: React.FC = () => {
  // Dummy data for the dashboard
  const stats = [
    { title: 'Total Patients', value: '1,234', change: '+12%', trend: 'up' },
    { title: 'Today\'s Appointments', value: '28', change: '+5%', trend: 'up' },
    { title: 'Pending Reports', value: '15', change: '-3%', trend: 'down' },
    { title: 'Revenue This Month', value: '$45,678', change: '+18%', trend: 'up' }
  ];

  const recentPatients = [
    { id: 1, name: 'John Smith', age: 45, lastVisit: '2024-01-15', status: 'Active' },
    { id: 2, name: 'Sarah Johnson', age: 32, lastVisit: '2024-01-14', status: 'Active' },
    { id: 3, name: 'Michael Brown', age: 58, lastVisit: '2024-01-13', status: 'Inactive' },
    { id: 4, name: 'Emily Davis', age: 29, lastVisit: '2024-01-12', status: 'Active' }
  ];

  const upcomingAppointments = [
    { id: 1, patient: 'Alice Wilson', time: '09:00 AM', type: 'Check-up', status: 'Confirmed' },
    { id: 2, patient: 'Robert Taylor', time: '10:30 AM', type: 'Follow-up', status: 'Confirmed' },
    { id: 3, patient: 'Lisa Anderson', time: '02:00 PM', type: 'Consultation', status: 'Pending' },
    { id: 4, patient: 'David Miller', time: '03:30 PM', type: 'Emergency', status: 'Confirmed' }
  ];

  return (
    <div className="provider-dashboard">
      <div className="dashboard-header">
        <div className="header-content">
          <h1>Provider Dashboard</h1>
          <p>Welcome back, Dr. Smith. Here's what's happening today.</p>
        </div>
        <div className="header-actions">
          <button className="btn-secondary">View Calendar</button>
          <button className="btn-primary">New Appointment</button>
        </div>
      </div>

      {/* Stats Cards */}
      <div className="stats-grid">
        {stats.map((stat, index) => (
          <div key={index} className="stat-card">
            <div className="stat-content">
              <h3 className="stat-title">{stat.title}</h3>
              <div className="stat-value">{stat.value}</div>
              <div className={`stat-change ${stat.trend}`}>
                {stat.change} from last month
              </div>
            </div>
            <div className="stat-icon">
              {stat.trend === 'up' ? '📈' : '📉'}
            </div>
          </div>
        ))}
      </div>

      <div className="dashboard-content">
        {/* Recent Patients */}
        <div className="dashboard-section">
          <div className="section-header">
            <h2>Recent Patients</h2>
            <button className="btn-text">View All</button>
          </div>
          <div className="table-container">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Patient Name</th>
                  <th>Age</th>
                  <th>Last Visit</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {recentPatients.map((patient) => (
                  <tr key={patient.id}>
                    <td>
                      <div className="patient-info">
                        <div className="patient-avatar">
                          {patient.name.charAt(0)}
                        </div>
                        <span>{patient.name}</span>
                      </div>
                    </td>
                    <td>{patient.age}</td>
                    <td>{patient.lastVisit}</td>
                    <td>
                      <span className={`status-badge ${patient.status.toLowerCase()}`}>
                        {patient.status}
                      </span>
                    </td>
                    <td>
                      <button className="btn-small">View</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        {/* Upcoming Appointments */}
        <div className="dashboard-section">
          <div className="section-header">
            <h2>Today's Appointments</h2>
            <button className="btn-text">View All</button>
          </div>
          <div className="appointments-list">
            {upcomingAppointments.map((appointment) => (
              <div key={appointment.id} className="appointment-card">
                <div className="appointment-time">
                  <div className="time">{appointment.time}</div>
                  <div className="date">Today</div>
                </div>
                <div className="appointment-details">
                  <h4>{appointment.patient}</h4>
                  <p className="appointment-type">{appointment.type}</p>
                  <span className={`status-badge ${appointment.status.toLowerCase()}`}>
                    {appointment.status}
                  </span>
                </div>
                <div className="appointment-actions">
                  <button className="btn-small">Reschedule</button>
                  <button className="btn-small">Cancel</button>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

export default ProviderDashboard; 