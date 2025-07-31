import React, { useState } from 'react';
import './ProviderPatients.css';

// Dummy patient data
const initialPatients = [
  {
    id: 'P001',
    name: 'Heena West',
    dob: '22-07-1940',
    contact: '(239) 555-0108',
    lastVisit: '-',
    photo: '',
  },
  {
    id: 'P002',
    name: 'Arlene McCoy',
    dob: '18-08-1940',
    contact: '(316) 555-0116',
    lastVisit: '-',
    photo: '',
  },
  // ...add more dummy patients as needed
];

const emptyPatient = {
  id: '',
  firstName: '',
  middleName: '',
  lastName: '',
  dob: '',
  gender: '',
  maritalStatus: '',
  timezone: '',
  language: '',
  ssn: '',
  race: '',
  ethnicity: '',
  homePhone: '',
  workPhone: '',
  mobilePhone: '',
  email: '',
  patientType: 'Patient',
  consent: 'Consented',
  centralAmerican: 'No',
  lastVisit: '-',
  photo: '',
};

const ProviderPatients: React.FC = () => {
  const [patients, setPatients] = useState(initialPatients);
  const [search, setSearch] = useState('');
  const [showAddModal, setShowAddModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showViewModal, setShowViewModal] = useState(false);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [selectedPatient, setSelectedPatient] = useState<any>(null);
  const [formPatient, setFormPatient] = useState<any>(emptyPatient);

  // Filtered patients
  const filteredPatients = patients.filter(
    (p) =>
      p.name.toLowerCase().includes(search.toLowerCase()) ||
      p.dob.includes(search) ||
      p.id.toLowerCase().includes(search.toLowerCase())
  );

  // Handlers
  const handleAdd = () => {
    setFormPatient({ ...emptyPatient, id: `P${String(patients.length + 1).padStart(3, '0')}` });
    setShowAddModal(true);
  };
  const handleEdit = (patient: any) => {
    setSelectedPatient(patient);
    setFormPatient({ 
      ...patient,
      firstName: patient.name.split(' ')[0] || '',
      middleName: patient.name.split(' ')[1] || '',
      lastName: patient.name.split(' ').slice(2).join(' ') || '',
    });
    setShowEditModal(true);
  };
  const handleView = (patient: any) => {
    setSelectedPatient(patient);
    setShowViewModal(true);
  };
  const handleDelete = (patient: any) => {
    setSelectedPatient(patient);
    setShowDeleteModal(true);
  };
  const closeModals = () => {
    setShowAddModal(false);
    setShowEditModal(false);
    setShowViewModal(false);
    setShowDeleteModal(false);
    setSelectedPatient(null);
    setFormPatient(emptyPatient);
  };

  // CRUD logic
  const handleAddSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const fullName = [formPatient.firstName, formPatient.middleName, formPatient.lastName].filter(Boolean).join(' ');
    const newPatient = { ...formPatient, name: fullName };
    setPatients([...patients, newPatient]);
    closeModals();
  };
  const handleEditSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const fullName = [formPatient.firstName, formPatient.middleName, formPatient.lastName].filter(Boolean).join(' ');
    const updatedPatient = { ...formPatient, name: fullName };
    setPatients(patients.map((p) => (p.id === formPatient.id ? updatedPatient : p)));
    closeModals();
  };
  const handleDeleteConfirm = () => {
    setPatients(patients.filter((p) => p.id !== selectedPatient.id));
    closeModals();
  };

  // Form change handler
  const handleFormChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setFormPatient((prev: any) => ({ ...prev, [name]: value }));
  };

  return (
    <div className="provider-patients-container">
      <div className="patients-header">
        <h1 className="patients-title">Patients List</h1>
        <button className="add-patient-btn" onClick={handleAdd}>New Patient</button>
      </div>
      <div className="patients-search-bar">
        <input
          type="text"
          placeholder="Search by patient name, DOB, or ID"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
      </div>
      <div className="patients-table-wrapper">
        <table className="patients-table">
          <thead>
            <tr>
              <th>Patient ID</th>
              <th>Name</th>
              <th>Date of Birth</th>
              <th>Contact</th>
              <th>Last Visit</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {filteredPatients.map((patient) => (
              <tr key={patient.id}>
                <td>{patient.id}</td>
                <td>
                  <div className="patient-name-cell">
                    <div className="patient-avatar">{patient.name.charAt(0)}</div>
                    <span>{patient.name}</span>
                  </div>
                </td>
                <td>{patient.dob}</td>
                <td>{patient.contact}</td>
                <td>{patient.lastVisit}</td>
                <td>
                  <div className="actions-menu">
                    <button onClick={() => handleView(patient)} title="View">👁️</button>
                    <button onClick={() => handleEdit(patient)} title="Edit">✏️</button>
                    <button onClick={() => handleDelete(patient)} title="Delete">🗑️</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {/* Pagination (dummy for now) */}
      <div className="patients-pagination">
        <span>Showing 1 to {filteredPatients.length} of {patients.length} results</span>
        <div className="pagination-controls">
          <button disabled>Previous</button>
          <button className="active">1</button>
          <button>2</button>
          <button>3</button>
          <button>Next</button>
        </div>
      </div>

      {/* Add Patient Modal */}
      {showAddModal && (
        <div className="modal-overlay">
          <div className="modal-card large">
            <div className="modal-header">
              <h2>Add Patient</h2>
              <button className="close-btn" onClick={closeModals}>×</button>
            </div>
            <form onSubmit={handleAddSubmit} className="modal-form">
              <div className="form-layout">
                {/* Profile Picture Section */}
                <div className="profile-section">
                  <div className="profile-upload">
                    <div className="upload-area">
                      <div className="upload-icon">
                        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                          <path d="M21 15V19C21 19.5304 20.7893 20.0391 20.4142 20.4142C20.0391 20.7893 19.5304 21 19 21H5C4.46957 21 3.96086 20.7893 3.58579 20.4142C3.21071 20.0391 3 19.5304 3 19V15" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                          <path d="M17 8L12 3L7 8" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                          <path d="M12 3V15" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                        </svg>
                      </div>
                      <span className="upload-text">Upload</span>
                    </div>
                  </div>
                </div>

                {/* Form Fields Section */}
                <div className="fields-section">
                  <div className="form-section">
                    <h3>Demographics</h3>
                    <div className="form-grid">
                      <div className="form-row">
                        <label>First Name *</label>
                        <input name="firstName" value={formPatient.firstName} onChange={handleFormChange} required placeholder="Enter Name" />
                      </div>
                      <div className="form-row">
                        <label>Middle Name</label>
                        <input name="middleName" value={formPatient.middleName} onChange={handleFormChange} placeholder="Enter Middle Name" />
                      </div>
                      <div className="form-row">
                        <label>Last Name *</label>
                        <input name="lastName" value={formPatient.lastName} onChange={handleFormChange} required placeholder="Enter Last Name" />
                      </div>
                      <div className="form-row">
                        <label>Date Of Birth *</label>
                        <div className="date-input-wrapper">
                          <input name="dob" type="date" value={formPatient.dob} onChange={handleFormChange} required />
                          <div className="calendar-icon">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                              <rect x="3" y="4" width="18" height="18" rx="2" ry="2" stroke="currentColor" strokeWidth="2"/>
                              <line x1="16" y1="2" x2="16" y2="6" stroke="currentColor" strokeWidth="2"/>
                              <line x1="8" y1="2" x2="8" y2="6" stroke="currentColor" strokeWidth="2"/>
                              <line x1="3" y1="10" x2="21" y2="10" stroke="currentColor" strokeWidth="2"/>
                            </svg>
                          </div>
                        </div>
                      </div>
                      <div className="form-row">
                        <label>Gender *</label>
                        <select name="gender" value={formPatient.gender} onChange={handleFormChange} required>
                          <option value="">Select</option>
                          <option value="Male">Male</option>
                          <option value="Female">Female</option>
                          <option value="Other">Other</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Marital Status</label>
                        <select name="maritalStatus" value={formPatient.maritalStatus} onChange={handleFormChange}>
                          <option value="">Select</option>
                          <option value="Single">Single</option>
                          <option value="Married">Married</option>
                          <option value="Divorced">Divorced</option>
                          <option value="Widowed">Widowed</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Timezone</label>
                        <select name="timezone" value={formPatient.timezone} onChange={handleFormChange}>
                          <option value="">Select</option>
                          <option value="Eastern Standard Time">Eastern Standard Time</option>
                          <option value="Central Standard Time">Central Standard Time</option>
                          <option value="Mountain Standard Time">Mountain Standard Time</option>
                          <option value="Pacific Standard Time">Pacific Standard Time</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Language</label>
                        <select name="language" value={formPatient.language} onChange={handleFormChange}>
                          <option value="">Select</option>
                          <option value="English (US)">English (US)</option>
                          <option value="Spanish">Spanish</option>
                          <option value="French">French</option>
                          <option value="German">German</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>SSN</label>
                        <input name="ssn" value={formPatient.ssn} onChange={handleFormChange} placeholder="Enter SSN" />
                      </div>
                      <div className="form-row">
                        <label>Race</label>
                        <select name="race" value={formPatient.race} onChange={handleFormChange}>
                          <option value="">Select Race</option>
                          <option value="White">White</option>
                          <option value="Black">Black</option>
                          <option value="Asian">Asian</option>
                          <option value="Hispanic">Hispanic</option>
                          <option value="Other">Other</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Ethnicity</label>
                        <select name="ethnicity" value={formPatient.ethnicity} onChange={handleFormChange}>
                          <option value="">Select Ethnicity</option>
                          <option value="Hispanic">Hispanic</option>
                          <option value="Non-Hispanic">Non-Hispanic</option>
                        </select>
                      </div>
                    </div>
                  </div>

                  <div className="form-section">
                    <h3>Contact Details</h3>
                    <div className="form-grid">
                      <div className="form-row">
                        <label>Home Phone</label>
                        <input name="homePhone" value={formPatient.homePhone} onChange={handleFormChange} placeholder="Enter Home Phone" />
                      </div>
                      <div className="form-row">
                        <label>Work Phone</label>
                        <input name="workPhone" value={formPatient.workPhone} onChange={handleFormChange} placeholder="Enter Work Phone" />
                      </div>
                      <div className="form-row">
                        <label>Mobile Phone</label>
                        <input name="mobilePhone" value={formPatient.mobilePhone} onChange={handleFormChange} placeholder="Enter Mobile Phone" />
                      </div>
                      <div className="form-row">
                        <label>Email</label>
                        <input name="email" type="email" value={formPatient.email} onChange={handleFormChange} placeholder="Enter Email" />
                      </div>
                    </div>
                  </div>

                  <div className="form-section">
                    <h3>Medical Status</h3>
                    <div className="form-grid">
                      <div className="form-row">
                        <label>Type</label>
                        <select name="patientType" value={formPatient.patientType} onChange={handleFormChange}>
                          <option value="Patient">Patient</option>
                          <option value="Guardian">Guardian</option>
                          <option value="Emergency Contact">Emergency Contact</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Consent</label>
                        <select name="consent" value={formPatient.consent} onChange={handleFormChange}>
                          <option value="Consented">Consented</option>
                          <option value="Not Consented">Not Consented</option>
                          <option value="Pending">Pending</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Central American</label>
                        <select name="centralAmerican" value={formPatient.centralAmerican} onChange={handleFormChange}>
                          <option value="No">No</option>
                          <option value="Yes">Yes</option>
                        </select>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div className="modal-actions">
                <button type="button" className="btn-outline" onClick={closeModals}>Cancel</button>
                <button type="submit" className="btn-primary">Add Patient</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Edit Patient Modal */}
      {showEditModal && (
        <div className="modal-overlay">
          <div className="modal-card large">
            <div className="modal-header">
              <h2>Edit Patient</h2>
              <button className="close-btn" onClick={closeModals}>×</button>
            </div>
            <form onSubmit={handleEditSubmit} className="modal-form">
              <div className="form-layout">
                {/* Profile Picture Section */}
                <div className="profile-section">
                  <div className="profile-upload">
                    <div className="profile-picture">
                      <div className="profile-avatar">
                        {formPatient.firstName ? formPatient.firstName.charAt(0) : 'P'}
                      </div>
                    </div>
                    <div className="upload-options">
                      <button type="button" className="upload-btn">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                          <path d="M21 15V19C21 19.5304 20.7893 20.0391 20.4142 20.4142C20.0391 20.7893 19.5304 21 19 21H5C4.46957 21 3.96086 20.7893 3.58579 20.4142C3.21071 20.0391 3 19.5304 3 19V15" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                          <path d="M17 8L12 3L7 8" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                          <path d="M12 3V15" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
                        </svg>
                        Upload Photo
                      </button>
                      <p className="upload-hint">Max. 800x800px</p>
                    </div>
                  </div>
                </div>

                {/* Form Fields Section */}
                <div className="fields-section">
                  <div className="form-section">
                    <h3>Demographics</h3>
                    <div className="form-grid">
                      <div className="form-row">
                        <label>First Name *</label>
                        <input name="firstName" value={formPatient.firstName} onChange={handleFormChange} required placeholder="Enter Name" />
                      </div>
                      <div className="form-row">
                        <label>Middle Name</label>
                        <input name="middleName" value={formPatient.middleName} onChange={handleFormChange} placeholder="Enter Middle Name" />
                      </div>
                      <div className="form-row">
                        <label>Last Name *</label>
                        <input name="lastName" value={formPatient.lastName} onChange={handleFormChange} required placeholder="Enter Last Name" />
                      </div>
                      <div className="form-row">
                        <label>Date of Birth *</label>
                        <div className="date-input-wrapper">
                          <input name="dob" type="date" value={formPatient.dob} onChange={handleFormChange} required />
                          <div className="calendar-icon">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                              <rect x="3" y="4" width="18" height="18" rx="2" ry="2" stroke="currentColor" strokeWidth="2"/>
                              <line x1="16" y1="2" x2="16" y2="6" stroke="currentColor" strokeWidth="2"/>
                              <line x1="8" y1="2" x2="8" y2="6" stroke="currentColor" strokeWidth="2"/>
                              <line x1="3" y1="10" x2="21" y2="10" stroke="currentColor" strokeWidth="2"/>
                            </svg>
                          </div>
                        </div>
                      </div>
                      <div className="form-row">
                        <label>Gender *</label>
                        <select name="gender" value={formPatient.gender} onChange={handleFormChange} required>
                          <option value="">Select</option>
                          <option value="Male">Male</option>
                          <option value="Female">Female</option>
                          <option value="Other">Other</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Marital Status</label>
                        <select name="maritalStatus" value={formPatient.maritalStatus} onChange={handleFormChange}>
                          <option value="">Select</option>
                          <option value="Single">Single</option>
                          <option value="Married">Married</option>
                          <option value="Divorced">Divorced</option>
                          <option value="Widowed">Widowed</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Timezone</label>
                        <select name="timezone" value={formPatient.timezone} onChange={handleFormChange}>
                          <option value="">Select</option>
                          <option value="Eastern Standard Time">Eastern Standard Time</option>
                          <option value="Central Standard Time">Central Standard Time</option>
                          <option value="Mountain Standard Time">Mountain Standard Time</option>
                          <option value="Pacific Standard Time">Pacific Standard Time</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Language</label>
                        <select name="language" value={formPatient.language} onChange={handleFormChange}>
                          <option value="">Select</option>
                          <option value="English (US)">English (US)</option>
                          <option value="Spanish">Spanish</option>
                          <option value="French">French</option>
                          <option value="German">German</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>SSN</label>
                        <input name="ssn" value={formPatient.ssn} onChange={handleFormChange} placeholder="Enter SSN" />
                      </div>
                      <div className="form-row">
                        <label>Race</label>
                        <select name="race" value={formPatient.race} onChange={handleFormChange}>
                          <option value="">Select Race</option>
                          <option value="White">White</option>
                          <option value="Black">Black</option>
                          <option value="Asian">Asian</option>
                          <option value="Hispanic">Hispanic</option>
                          <option value="Other">Other</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Ethnicity</label>
                        <select name="ethnicity" value={formPatient.ethnicity} onChange={handleFormChange}>
                          <option value="">Select Ethnicity</option>
                          <option value="Hispanic">Hispanic</option>
                          <option value="Non-Hispanic">Non-Hispanic</option>
                        </select>
                      </div>
                    </div>
                  </div>

                  <div className="form-section">
                    <h3>Contact Details</h3>
                    <div className="form-grid">
                      <div className="form-row">
                        <label>Home Phone</label>
                        <input name="homePhone" value={formPatient.homePhone} onChange={handleFormChange} placeholder="Enter Home Phone" />
                      </div>
                      <div className="form-row">
                        <label>Work Phone</label>
                        <input name="workPhone" value={formPatient.workPhone} onChange={handleFormChange} placeholder="Enter Work Phone" />
                      </div>
                      <div className="form-row">
                        <label>Mobile Phone</label>
                        <input name="mobilePhone" value={formPatient.mobilePhone} onChange={handleFormChange} placeholder="Enter Mobile Phone" />
                      </div>
                      <div className="form-row">
                        <label>Email</label>
                        <input name="email" type="email" value={formPatient.email} onChange={handleFormChange} placeholder="Enter Email" />
                      </div>
                    </div>
                  </div>

                  <div className="form-section">
                    <h3>Medical Status</h3>
                    <div className="form-grid">
                      <div className="form-row">
                        <label>Type</label>
                        <select name="patientType" value={formPatient.patientType} onChange={handleFormChange}>
                          <option value="Patient">Patient</option>
                          <option value="Guardian">Guardian</option>
                          <option value="Emergency Contact">Emergency Contact</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Consent</label>
                        <select name="consent" value={formPatient.consent} onChange={handleFormChange}>
                          <option value="Consented">Consented</option>
                          <option value="Not Consented">Not Consented</option>
                          <option value="Pending">Pending</option>
                        </select>
                      </div>
                      <div className="form-row">
                        <label>Central American</label>
                        <select name="centralAmerican" value={formPatient.centralAmerican} onChange={handleFormChange}>
                          <option value="No">No</option>
                          <option value="Yes">Yes</option>
                        </select>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div className="modal-actions">
                <button type="button" className="btn-outline" onClick={closeModals}>Cancel</button>
                <button type="submit" className="btn-primary">Save</button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* View Patient Modal */}
      {showViewModal && selectedPatient && (
        <div className="modal-overlay">
          <div className="modal-card large">
            <div className="modal-header">
              <h2>Patient Details</h2>
              <button className="close-btn" onClick={closeModals}>×</button>
            </div>
            <div className="patient-details-view">
              <div className="patient-avatar large">{selectedPatient.name.charAt(0)}</div>
              <div className="patient-info">
                <h3>{selectedPatient.name}</h3>
                <p>Patient ID: {selectedPatient.id}</p>
              </div>
            </div>
            <div className="details-sections">
              <div className="details-section">
                <h4>Demographics</h4>
                <div className="details-grid">
                  <div><strong>First Name:</strong> {selectedPatient.firstName || selectedPatient.name.split(' ')[0] || '-'}</div>
                  <div><strong>Middle Name:</strong> {selectedPatient.middleName || selectedPatient.name.split(' ')[1] || '-'}</div>
                  <div><strong>Last Name:</strong> {selectedPatient.lastName || selectedPatient.name.split(' ').slice(2).join(' ') || '-'}</div>
                  <div><strong>Date of Birth:</strong> {selectedPatient.dob || '-'}</div>
                  <div><strong>Gender:</strong> {selectedPatient.gender || '-'}</div>
                  <div><strong>Marital Status:</strong> {selectedPatient.maritalStatus || '-'}</div>
                  <div><strong>SSN:</strong> {selectedPatient.ssn ? '***-**-' + selectedPatient.ssn.slice(-4) : '-'}</div>
                  <div><strong>Race:</strong> {selectedPatient.race || '-'}</div>
                  <div><strong>Ethnicity:</strong> {selectedPatient.ethnicity || '-'}</div>
                </div>
              </div>
              <div className="details-section">
                <h4>Contact Details</h4>
                <div className="details-grid">
                  <div><strong>Home:</strong> {selectedPatient.homePhone || '-'}</div>
                  <div><strong>Work:</strong> {selectedPatient.workPhone || '-'}</div>
                  <div><strong>Mobile:</strong> {selectedPatient.mobilePhone || '-'}</div>
                  <div><strong>Email:</strong> {selectedPatient.email || '-'}</div>
                </div>
              </div>
              <div className="details-section">
                <h4>Medical Status</h4>
                <div className="details-grid">
                  <div><strong>Timezone:</strong> {selectedPatient.timezone || '-'}</div>
                  <div><strong>Language:</strong> {selectedPatient.language || '-'}</div>
                  <div><strong>Type:</strong> {selectedPatient.patientType || 'Patient'}</div>
                  <div><strong>Consent:</strong> {selectedPatient.consent || '-'}</div>
                  <div><strong>Central American:</strong> {selectedPatient.centralAmerican || '-'}</div>
                </div>
              </div>
            </div>
            <div className="modal-actions">
              <button type="button" className="btn-outline" onClick={closeModals}>Close</button>
            </div>
          </div>
        </div>
      )}

      {/* Delete Patient Modal */}
      {showDeleteModal && selectedPatient && (
        <div className="modal-overlay">
          <div className="modal-card">
            <h2>Delete Patient</h2>
            <p>Are you sure you want to delete <strong>{selectedPatient.name}</strong>?</p>
            <div className="modal-actions">
              <button type="button" className="btn-outline" onClick={closeModals}>Cancel</button>
              <button type="button" className="btn-danger" onClick={handleDeleteConfirm}>Delete</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default ProviderPatients; 