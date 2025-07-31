import React, { useState } from 'react';
import './ProviderAvailability.css';

interface AvailabilitySlot {
  id: string;
  date: string;
  startTime: string;
  endTime: string;
  timezone: string;
  appointmentType: string;
  slotDuration: number;
  breakDuration: number;
  maxAppointments: number;
  location: {
    type: string;
    address: string;
    room: string;
  };
  pricing: {
    fee: number;
    currency: string;
    insuranceAccepted: boolean;
  };
  notes: string;
  specialRequirements: string[];
  isRecurring: boolean;
  recurrencePattern?: string;
  endDate?: string;
  status: 'available' | 'booked' | 'cancelled';
}

const ProviderAvailability: React.FC = () => {
  const [selectedDate, setSelectedDate] = useState(new Date());
  const [viewMode, setViewMode] = useState<'calendar' | 'list'>('calendar');
  const [showSlotForm, setShowSlotForm] = useState(false);
  const [editingSlot, setEditingSlot] = useState<AvailabilitySlot | null>(null);
  const [selectedSlot, setSelectedSlot] = useState<AvailabilitySlot | null>(null);

  // Mock data for availability slots
  const [availabilitySlots, setAvailabilitySlots] = useState<AvailabilitySlot[]>([
    {
      id: '1',
      date: '2024-02-20',
      startTime: '09:00',
      endTime: '17:00',
      timezone: 'America/New_York',
      appointmentType: 'consultation',
      slotDuration: 30,
      breakDuration: 15,
      maxAppointments: 16,
      location: {
        type: 'physical',
        address: '123 Medical Center Dr, Suite 100',
        room: 'Room 101'
      },
      pricing: {
        fee: 150,
        currency: 'USD',
        insuranceAccepted: true
      },
      notes: 'General consultations available',
      specialRequirements: ['New patients welcome', 'Insurance accepted'],
      isRecurring: true,
      recurrencePattern: 'weekly',
      endDate: '2024-12-31',
      status: 'available'
    },
    {
      id: '2',
      date: '2024-02-21',
      startTime: '10:00',
      endTime: '16:00',
      timezone: 'America/New_York',
      appointmentType: 'follow-up',
      slotDuration: 45,
      breakDuration: 15,
      maxAppointments: 8,
      location: {
        type: 'virtual',
        address: 'Video consultation',
        room: 'Online'
      },
      pricing: {
        fee: 120,
        currency: 'USD',
        insuranceAccepted: true
      },
      notes: 'Follow-up appointments only',
      specialRequirements: ['Video call required', 'Stable internet connection'],
      isRecurring: false,
      status: 'available'
    }
  ]);

  const [slotForm, setSlotForm] = useState({
    date: '',
    startTime: '',
    endTime: '',
    timezone: 'America/New_York',
    appointmentType: 'consultation',
    slotDuration: 30,
    breakDuration: 15,
    maxAppointments: 1,
    location: {
      type: 'physical',
      address: '',
      room: ''
    },
    pricing: {
      fee: 0,
      currency: 'USD',
      insuranceAccepted: true
    },
    notes: '',
    specialRequirements: [],
    isRecurring: false,
    recurrencePattern: 'none',
    endDate: ''
  });

  const timezones = [
    'America/New_York',
    'America/Chicago',
    'America/Denver',
    'America/Los_Angeles',
    'Europe/London',
    'Europe/Paris',
    'Asia/Tokyo',
    'Australia/Sydney'
  ];

  const appointmentTypes = [
    'consultation',
    'follow-up',
    'emergency',
    'routine-checkup',
    'specialist-consultation',
    'procedure'
  ];

  const locationTypes = [
    'physical',
    'virtual',
    'home-visit',
    'clinic',
    'hospital'
  ];

  const recurrencePatterns = [
    'none',
    'daily',
    'weekly',
    'monthly'
  ];

  const handleSlotFormChange = (field: string, value: any) => {
    if (field.includes('.')) {
      const [parent, child] = field.split('.');
      setSlotForm(prev => ({
        ...prev,
        [parent]: {
          ...prev[parent as keyof typeof prev],
          [child]: value
        }
      }));
    } else {
      setSlotForm(prev => ({
        ...prev,
        [field]: value
      }));
    }
  };

  const validateSlotForm = (): boolean => {
    if (!slotForm.date || !slotForm.startTime || !slotForm.endTime) {
      return false;
    }

    const startTime = new Date(`2000-01-01T${slotForm.startTime}`);
    const endTime = new Date(`2000-01-01T${slotForm.endTime}`);
    
    if (startTime >= endTime) {
      return false;
    }

    if (slotForm.slotDuration < 15 || slotForm.slotDuration > 120) {
      return false;
    }

    if (slotForm.location.type === 'physical' && !slotForm.location.address) {
      return false;
    }

    return true;
  };

  const handleCreateSlot = () => {
    if (!validateSlotForm()) {
      return;
    }

    const newSlot: AvailabilitySlot = {
      id: Date.now().toString(),
      date: slotForm.date,
      startTime: slotForm.startTime,
      endTime: slotForm.endTime,
      timezone: slotForm.timezone,
      appointmentType: slotForm.appointmentType,
      slotDuration: slotForm.slotDuration,
      breakDuration: slotForm.breakDuration,
      maxAppointments: slotForm.maxAppointments,
      location: slotForm.location,
      pricing: slotForm.pricing,
      notes: slotForm.notes,
      specialRequirements: slotForm.specialRequirements,
      isRecurring: slotForm.isRecurring,
      recurrencePattern: slotForm.recurrencePattern,
      endDate: slotForm.endDate,
      status: 'available'
    };

    setAvailabilitySlots(prev => [...prev, newSlot]);
    setShowSlotForm(false);
    resetSlotForm();
  };

  const handleEditSlot = (slot: AvailabilitySlot) => {
    setEditingSlot(slot);
    setSlotForm({
      date: slot.date,
      startTime: slot.startTime,
      endTime: slot.endTime,
      timezone: slot.timezone,
      appointmentType: slot.appointmentType,
      slotDuration: slot.slotDuration,
      breakDuration: slot.breakDuration,
      maxAppointments: slot.maxAppointments,
      location: slot.location,
      pricing: slot.pricing,
      notes: slot.notes,
      specialRequirements: slot.specialRequirements,
      isRecurring: slot.isRecurring,
      recurrencePattern: slot.recurrencePattern || 'none',
      endDate: slot.endDate || ''
    });
    setShowSlotForm(true);
  };

  const handleUpdateSlot = () => {
    if (!validateSlotForm() || !editingSlot) {
      return;
    }

    const updatedSlot: AvailabilitySlot = {
      ...editingSlot,
      date: slotForm.date,
      startTime: slotForm.startTime,
      endTime: slotForm.endTime,
      timezone: slotForm.timezone,
      appointmentType: slotForm.appointmentType,
      slotDuration: slotForm.slotDuration,
      breakDuration: slotForm.breakDuration,
      maxAppointments: slotForm.maxAppointments,
      location: slotForm.location,
      pricing: slotForm.pricing,
      notes: slotForm.notes,
      specialRequirements: slotForm.specialRequirements,
      isRecurring: slotForm.isRecurring,
      recurrencePattern: slotForm.recurrencePattern,
      endDate: slotForm.endDate
    };

    setAvailabilitySlots(prev => 
      prev.map(slot => slot.id === editingSlot.id ? updatedSlot : slot)
    );
    setShowSlotForm(false);
    setEditingSlot(null);
    resetSlotForm();
  };

  const handleDeleteSlot = (slotId: string) => {
    if (window.confirm('Are you sure you want to delete this availability slot?')) {
      setAvailabilitySlots(prev => prev.filter(slot => slot.id !== slotId));
    }
  };

  const resetSlotForm = () => {
    setSlotForm({
      date: '',
      startTime: '',
      endTime: '',
      timezone: 'America/New_York',
      appointmentType: 'consultation',
      slotDuration: 30,
      breakDuration: 15,
      maxAppointments: 1,
      location: {
        type: 'physical',
        address: '',
        room: ''
      },
      pricing: {
        fee: 0,
        currency: 'USD',
        insuranceAccepted: true
      },
      notes: '',
      specialRequirements: [],
      isRecurring: false,
      recurrencePattern: 'none',
      endDate: ''
    });
  };

  const formatTime = (time: string) => {
    const [hours, minutes] = time.split(':');
    const hour = parseInt(hours);
    const ampm = hour >= 12 ? 'PM' : 'AM';
    const displayHour = hour % 12 || 12;
    return `${displayHour}:${minutes} ${ampm}`;
  };

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      weekday: 'short',
      month: 'short',
      day: 'numeric'
    });
  };

  return (
    <div className="provider-availability">
      <div className="availability-header">
        <div className="header-content">
          <h1>Manage Availability</h1>
          <p>Set your availability and manage appointment slots</p>
        </div>
        <div className="header-actions">
          <button 
            className="btn-primary"
            onClick={() => {
              setShowSlotForm(true);
              setEditingSlot(null);
              resetSlotForm();
            }}
          >
            + Add Availability
          </button>
          <div className="view-toggle">
            <button 
              className={`toggle-btn ${viewMode === 'calendar' ? 'active' : ''}`}
              onClick={() => setViewMode('calendar')}
            >
              📅 Calendar
            </button>
            <button 
              className={`toggle-btn ${viewMode === 'list' ? 'active' : ''}`}
              onClick={() => setViewMode('list')}
            >
              📋 List
            </button>
          </div>
        </div>
      </div>

      <div className="availability-content">
        {viewMode === 'calendar' ? (
          <div className="calendar-view">
            <div className="calendar-header">
              <button className="calendar-nav">←</button>
              <h2>February 2024</h2>
              <button className="calendar-nav">→</button>
            </div>
            <div className="calendar-grid">
              {/* Calendar implementation would go here */}
              <div className="calendar-placeholder">
                <p>Calendar view coming soon...</p>
                <p>Currently showing list view for better functionality</p>
              </div>
            </div>
          </div>
        ) : (
          <div className="list-view">
            <div className="slots-list">
              {availabilitySlots.map(slot => (
                <div key={slot.id} className="slot-card">
                  <div className="slot-header">
                    <div className="slot-date">
                      <span className="date">{formatDate(slot.date)}</span>
                      <span className="time">
                        {formatTime(slot.startTime)} - {formatTime(slot.endTime)}
                      </span>
                    </div>
                    <div className="slot-status">
                      <span className={`status-badge status-${slot.status}`}>
                        {slot.status}
                      </span>
                    </div>
                  </div>
                  
                  <div className="slot-details">
                    <div className="detail-row">
                      <span className="label">Type:</span>
                      <span className="value">{slot.appointmentType}</span>
                    </div>
                    <div className="detail-row">
                      <span className="label">Duration:</span>
                      <span className="value">{slot.slotDuration} min slots</span>
                    </div>
                    <div className="detail-row">
                      <span className="label">Location:</span>
                      <span className="value">{slot.location.type} - {slot.location.address}</span>
                    </div>
                    <div className="detail-row">
                      <span className="label">Pricing:</span>
                      <span className="value">${slot.pricing.fee} {slot.pricing.currency}</span>
                    </div>
                    {slot.notes && (
                      <div className="detail-row">
                        <span className="label">Notes:</span>
                        <span className="value">{slot.notes}</span>
                      </div>
                    )}
                    {slot.specialRequirements.length > 0 && (
                      <div className="detail-row">
                        <span className="label">Requirements:</span>
                        <div className="requirements-tags">
                          {slot.specialRequirements.map((req, index) => (
                            <span key={index} className="requirement-tag">{req}</span>
                          ))}
                        </div>
                      </div>
                    )}
                  </div>

                  <div className="slot-actions">
                    <button 
                      className="btn-small"
                      onClick={() => handleEditSlot(slot)}
                    >
                      Edit
                    </button>
                    <button 
                      className="btn-small btn-outline"
                      onClick={() => setSelectedSlot(slot)}
                    >
                      View
                    </button>
                    <button 
                      className="btn-small btn-danger"
                      onClick={() => handleDeleteSlot(slot.id)}
                    >
                      Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>

      {/* Slot Creation/Edit Form Modal */}
      {showSlotForm && (
        <div className="modal-overlay">
          <div className="modal-card large">
            <div className="modal-header">
              <h2>{editingSlot ? 'Edit Availability Slot' : 'Add Availability Slot'}</h2>
              <button 
                className="close-btn"
                onClick={() => {
                  setShowSlotForm(false);
                  setEditingSlot(null);
                  resetSlotForm();
                }}
              >
                ×
              </button>
            </div>

            <form className="slot-form" onSubmit={(e) => {
              e.preventDefault();
              editingSlot ? handleUpdateSlot() : handleCreateSlot();
            }}>
              <div className="form-grid">
                {/* Basic Information */}
                <div className="form-section">
                  <h3>Basic Information</h3>
                  <div className="form-row">
                    <label>Date *</label>
                    <input
                      type="date"
                      value={slotForm.date}
                      onChange={(e) => handleSlotFormChange('date', e.target.value)}
                      required
                    />
                  </div>
                  <div className="form-row">
                    <label>Start Time *</label>
                    <input
                      type="time"
                      value={slotForm.startTime}
                      onChange={(e) => handleSlotFormChange('startTime', e.target.value)}
                      required
                    />
                  </div>
                  <div className="form-row">
                    <label>End Time *</label>
                    <input
                      type="time"
                      value={slotForm.endTime}
                      onChange={(e) => handleSlotFormChange('endTime', e.target.value)}
                      required
                    />
                  </div>
                  <div className="form-row">
                    <label>Timezone</label>
                    <select
                      value={slotForm.timezone}
                      onChange={(e) => handleSlotFormChange('timezone', e.target.value)}
                    >
                      {timezones.map(tz => (
                        <option key={tz} value={tz}>{tz}</option>
                      ))}
                    </select>
                  </div>
                </div>

                {/* Appointment Settings */}
                <div className="form-section">
                  <h3>Appointment Settings</h3>
                  <div className="form-row">
                    <label>Appointment Type</label>
                    <select
                      value={slotForm.appointmentType}
                      onChange={(e) => handleSlotFormChange('appointmentType', e.target.value)}
                    >
                      {appointmentTypes.map(type => (
                        <option key={type} value={type}>{type}</option>
                      ))}
                    </select>
                  </div>
                  <div className="form-row">
                    <label>Slot Duration (minutes)</label>
                    <input
                      type="number"
                      min="15"
                      max="120"
                      value={slotForm.slotDuration}
                      onChange={(e) => handleSlotFormChange('slotDuration', parseInt(e.target.value))}
                    />
                  </div>
                  <div className="form-row">
                    <label>Break Duration (minutes)</label>
                    <input
                      type="number"
                      min="0"
                      max="60"
                      value={slotForm.breakDuration}
                      onChange={(e) => handleSlotFormChange('breakDuration', parseInt(e.target.value))}
                    />
                  </div>
                  <div className="form-row">
                    <label>Max Appointments</label>
                    <input
                      type="number"
                      min="1"
                      value={slotForm.maxAppointments}
                      onChange={(e) => handleSlotFormChange('maxAppointments', parseInt(e.target.value))}
                    />
                  </div>
                </div>

                {/* Location Information */}
                <div className="form-section">
                  <h3>Location</h3>
                  <div className="form-row">
                    <label>Location Type</label>
                    <select
                      value={slotForm.location.type}
                      onChange={(e) => handleSlotFormChange('location.type', e.target.value)}
                    >
                      {locationTypes.map(type => (
                        <option key={type} value={type}>{type}</option>
                      ))}
                    </select>
                  </div>
                  <div className="form-row">
                    <label>Address</label>
                    <input
                      type="text"
                      value={slotForm.location.address}
                      onChange={(e) => handleSlotFormChange('location.address', e.target.value)}
                      placeholder="Enter address"
                    />
                  </div>
                  <div className="form-row">
                    <label>Room/Details</label>
                    <input
                      type="text"
                      value={slotForm.location.room}
                      onChange={(e) => handleSlotFormChange('location.room', e.target.value)}
                      placeholder="Room number or additional details"
                    />
                  </div>
                </div>

                {/* Pricing Information */}
                <div className="form-section">
                  <h3>Pricing</h3>
                  <div className="form-row">
                    <label>Fee</label>
                    <input
                      type="number"
                      min="0"
                      value={slotForm.pricing.fee}
                      onChange={(e) => handleSlotFormChange('pricing.fee', parseFloat(e.target.value))}
                    />
                  </div>
                  <div className="form-row">
                    <label>Currency</label>
                    <select
                      value={slotForm.pricing.currency}
                      onChange={(e) => handleSlotFormChange('pricing.currency', e.target.value)}
                    >
                      <option value="USD">USD</option>
                      <option value="EUR">EUR</option>
                      <option value="GBP">GBP</option>
                    </select>
                  </div>
                  <div className="form-row">
                    <label>
                      <input
                        type="checkbox"
                        checked={slotForm.pricing.insuranceAccepted}
                        onChange={(e) => handleSlotFormChange('pricing.insuranceAccepted', e.target.checked)}
                      />
                      Accept Insurance
                    </label>
                  </div>
                </div>

                {/* Recurrence Settings */}
                <div className="form-section">
                  <h3>Recurrence</h3>
                  <div className="form-row">
                    <label>
                      <input
                        type="checkbox"
                        checked={slotForm.isRecurring}
                        onChange={(e) => handleSlotFormChange('isRecurring', e.target.checked)}
                      />
                      Make Recurring
                    </label>
                  </div>
                  {slotForm.isRecurring && (
                    <>
                      <div className="form-row">
                        <label>Recurrence Pattern</label>
                        <select
                          value={slotForm.recurrencePattern}
                          onChange={(e) => handleSlotFormChange('recurrencePattern', e.target.value)}
                        >
                          {recurrencePatterns.map(pattern => (
                            <option key={pattern} value={pattern}>{pattern}</option>
                          ))}
                        </select>
                      </div>
                      <div className="form-row">
                        <label>End Date</label>
                        <input
                          type="date"
                          value={slotForm.endDate}
                          onChange={(e) => handleSlotFormChange('endDate', e.target.value)}
                        />
                      </div>
                    </>
                  )}
                </div>

                {/* Notes and Requirements */}
                <div className="form-section full-width">
                  <h3>Additional Information</h3>
                  <div className="form-row">
                    <label>Notes</label>
                    <textarea
                      value={slotForm.notes}
                      onChange={(e) => handleSlotFormChange('notes', e.target.value)}
                      placeholder="Additional notes about this availability slot"
                      rows={3}
                    />
                  </div>
                </div>
              </div>

              <div className="modal-actions">
                <button 
                  type="button" 
                  className="btn-outline"
                  onClick={() => {
                    setShowSlotForm(false);
                    setEditingSlot(null);
                    resetSlotForm();
                  }}
                >
                  Cancel
                </button>
                <button 
                  type="submit" 
                  className="btn-primary"
                  disabled={!validateSlotForm()}
                >
                  {editingSlot ? 'Update Slot' : 'Create Slot'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Slot Details Modal */}
      {selectedSlot && (
        <div className="modal-overlay">
          <div className="modal-card">
            <div className="modal-header">
              <h2>Slot Details</h2>
              <button 
                className="close-btn"
                onClick={() => setSelectedSlot(null)}
              >
                ×
              </button>
            </div>
            <div className="slot-details-view">
              <div className="detail-section">
                <h4>Basic Information</h4>
                <div className="details-grid">
                  <div className="detail-item">
                    <span className="label">Date:</span>
                    <span className="value">{formatDate(selectedSlot.date)}</span>
                  </div>
                  <div className="detail-item">
                    <span className="label">Time:</span>
                    <span className="value">
                      {formatTime(selectedSlot.startTime)} - {formatTime(selectedSlot.endTime)}
                    </span>
                  </div>
                  <div className="detail-item">
                    <span className="label">Timezone:</span>
                    <span className="value">{selectedSlot.timezone}</span>
                  </div>
                  <div className="detail-item">
                    <span className="label">Type:</span>
                    <span className="value">{selectedSlot.appointmentType}</span>
                  </div>
                </div>
              </div>

              <div className="detail-section">
                <h4>Settings</h4>
                <div className="details-grid">
                  <div className="detail-item">
                    <span className="label">Slot Duration:</span>
                    <span className="value">{selectedSlot.slotDuration} minutes</span>
                  </div>
                  <div className="detail-item">
                    <span className="label">Break Duration:</span>
                    <span className="value">{selectedSlot.breakDuration} minutes</span>
                  </div>
                  <div className="detail-item">
                    <span className="label">Max Appointments:</span>
                    <span className="value">{selectedSlot.maxAppointments}</span>
                  </div>
                </div>
              </div>

              <div className="detail-section">
                <h4>Location</h4>
                <div className="details-grid">
                  <div className="detail-item">
                    <span className="label">Type:</span>
                    <span className="value">{selectedSlot.location.type}</span>
                  </div>
                  <div className="detail-item">
                    <span className="label">Address:</span>
                    <span className="value">{selectedSlot.location.address}</span>
                  </div>
                  {selectedSlot.location.room && (
                    <div className="detail-item">
                      <span className="label">Room:</span>
                      <span className="value">{selectedSlot.location.room}</span>
                    </div>
                  )}
                </div>
              </div>

              <div className="detail-section">
                <h4>Pricing</h4>
                <div className="details-grid">
                  <div className="detail-item">
                    <span className="label">Fee:</span>
                    <span className="value">${selectedSlot.pricing.fee} {selectedSlot.pricing.currency}</span>
                  </div>
                  <div className="detail-item">
                    <span className="label">Insurance Accepted:</span>
                    <span className="value">{selectedSlot.pricing.insuranceAccepted ? 'Yes' : 'No'}</span>
                  </div>
                </div>
              </div>

              {selectedSlot.notes && (
                <div className="detail-section">
                  <h4>Notes</h4>
                  <p>{selectedSlot.notes}</p>
                </div>
              )}

              {selectedSlot.specialRequirements.length > 0 && (
                <div className="detail-section">
                  <h4>Special Requirements</h4>
                  <div className="requirements-tags">
                    {selectedSlot.specialRequirements.map((req, index) => (
                      <span key={index} className="requirement-tag">{req}</span>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default ProviderAvailability; 