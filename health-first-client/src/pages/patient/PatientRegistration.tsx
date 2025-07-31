import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './PatientRegistration.css';

interface FormData {
  // Personal Information
  first_name: string;
  last_name: string;
  email: string;
  phone_number: string;
  password: string;
  confirm_password: string;
  date_of_birth: string;
  gender: string;
  
  // Address
  street: string;
  city: string;
  state: string;
  zip: string;
  
  // Emergency Contact (optional)
  emergency_name: string;
  emergency_phone: string;
  emergency_relationship: string;
  
  // Insurance Info (optional)
  insurance_provider: string;
  insurance_policy_number: string;
  
  // Medical History (optional)
  medical_history: string;
}

interface FormErrors {
  [key: string]: string;
}

const PatientRegistration: React.FC = () => {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [isLoading, setIsLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [passwordStrength, setPasswordStrength] = useState({
    score: 0,
    feedback: ''
  });

  const [formData, setFormData] = useState<FormData>({
    first_name: '',
    last_name: '',
    email: '',
    phone_number: '',
    password: '',
    confirm_password: '',
    date_of_birth: '',
    gender: '',
    street: '',
    city: '',
    state: '',
    zip: '',
    emergency_name: '',
    emergency_phone: '',
    emergency_relationship: '',
    insurance_provider: '',
    insurance_policy_number: '',
    medical_history: ''
  });

  const [errors, setErrors] = useState<FormErrors>({});

  // Password strength checker
  const checkPasswordStrength = (password: string) => {
    let score = 0;
    let feedback = '';

    if (password.length >= 8) score++;
    if (/[a-z]/.test(password)) score++;
    if (/[A-Z]/.test(password)) score++;
    if (/[0-9]/.test(password)) score++;
    if (/[^A-Za-z0-9]/.test(password)) score++;

    switch (score) {
      case 0:
      case 1:
        feedback = 'Very Weak';
        break;
      case 2:
        feedback = 'Weak';
        break;
      case 3:
        feedback = 'Fair';
        break;
      case 4:
        feedback = 'Good';
        break;
      case 5:
        feedback = 'Strong';
        break;
    }

    return { score, feedback };
  };

  // Phone number masking
  const formatPhoneNumber = (value: string) => {
    const phoneNumber = value.replace(/\D/g, '');
    if (phoneNumber.length === 0) {
      return '';
    } else if (phoneNumber.length <= 3) {
      return `(${phoneNumber}`;
    } else if (phoneNumber.length <= 6) {
      return `(${phoneNumber.slice(0, 3)}) ${phoneNumber.slice(3)}`;
    } else {
      return `(${phoneNumber.slice(0, 3)}) ${phoneNumber.slice(3, 6)}-${phoneNumber.slice(6, 10)}`;
    }
  };

  // ZIP code masking
  const formatZipCode = (value: string) => {
    const zipCode = value.replace(/\D/g, '');
    if (zipCode.length === 0) {
      return '';
    } else if (zipCode.length <= 5) {
      return zipCode;
    } else {
      return `${zipCode.slice(0, 5)}-${zipCode.slice(5, 9)}`;
    }
  };

  // Calculate age from date of birth
  const calculateAge = (dateOfBirth: string): number => {
    const today = new Date();
    const birthDate = new Date(dateOfBirth);
    let age = today.getFullYear() - birthDate.getFullYear();
    const monthDiff = today.getMonth() - birthDate.getMonth();
    
    if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthDate.getDate())) {
      age--;
    }
    
    return age;
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    let formattedValue = value;

    // Apply input masking
    if (name === 'phone_number' || name === 'emergency_phone') {
      formattedValue = formatPhoneNumber(value);
    } else if (name === 'zip') {
      formattedValue = formatZipCode(value);
    }

    setFormData(prev => ({
      ...prev,
      [name]: formattedValue
    }));

    // Clear error when user starts typing
    if (errors[name]) {
      setErrors(prev => {
        const newErrors = { ...prev };
        delete newErrors[name];
        return newErrors;
      });
    }

    // Update password strength
    if (name === 'password') {
      setPasswordStrength(checkPasswordStrength(value));
    }
  };

  const validateField = (name: string, value: string): string => {
    switch (name) {
      case 'first_name':
        if (!value.trim()) return 'First name is required';
        if (value.length < 2) return 'First name must be at least 2 characters';
        if (value.length > 50) return 'First name must be less than 50 characters';
        break;

      case 'last_name':
        if (!value.trim()) return 'Last name is required';
        if (value.length < 2) return 'Last name must be at least 2 characters';
        if (value.length > 50) return 'Last name must be less than 50 characters';
        break;

      case 'email':
        if (!value.trim()) return 'Email is required';
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(value)) return 'Please enter a valid email address';
        break;

      case 'phone_number':
        if (!value.trim()) return 'Phone number is required';
        const phoneRegex = /^\(\d{3}\) \d{3}-\d{4}$/;
        if (!phoneRegex.test(value)) return 'Please enter a valid phone number';
        break;

      case 'password':
        if (!value) return 'Password is required';
        if (value.length < 8) return 'Password must be at least 8 characters';
        if (!/[A-Z]/.test(value)) return 'Password must contain at least one uppercase letter';
        if (!/[a-z]/.test(value)) return 'Password must contain at least one lowercase letter';
        if (!/[0-9]/.test(value)) return 'Password must contain at least one number';
        if (!/[^A-Za-z0-9]/.test(value)) return 'Password must contain at least one special character';
        break;

      case 'confirm_password':
        if (!value) return 'Please confirm your password';
        if (value !== formData.password) return 'Passwords do not match';
        break;

      case 'date_of_birth':
        if (!value) return 'Date of birth is required';
        const age = calculateAge(value);
        if (age < 13) return 'You must be at least 13 years old to register';
        if (age > 120) return 'Please enter a valid date of birth';
        break;

      case 'gender':
        if (!value) return 'Please select a gender';
        break;

      case 'street':
        if (!value.trim()) return 'Street address is required';
        if (value.length > 200) return 'Street address must be less than 200 characters';
        break;

      case 'city':
        if (!value.trim()) return 'City is required';
        if (value.length > 100) return 'City must be less than 100 characters';
        break;

      case 'state':
        if (!value.trim()) return 'State is required';
        if (value.length > 50) return 'State must be less than 50 characters';
        break;

      case 'zip':
        if (!value.trim()) return 'ZIP code is required';
        const zipRegex = /^\d{5}(-\d{4})?$/;
        if (!zipRegex.test(value)) return 'Please enter a valid ZIP code';
        break;

      case 'emergency_phone':
        if (value.trim() && !/^\(\d{3}\) \d{3}-\d{4}$/.test(value)) {
          return 'Please enter a valid phone number';
        }
        break;

      case 'emergency_name':
        if (value.trim() && value.length > 100) return 'Emergency contact name must be less than 100 characters';
        break;

      case 'emergency_relationship':
        if (value.trim() && value.length > 50) return 'Relationship must be less than 50 characters';
        break;
    }
    return '';
  };

  const handleBlur = (e: React.FocusEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    const error = validateField(name, value);
    setErrors(prev => ({
      ...prev,
      [name]: error
    }));
  };

  const validateForm = (): boolean => {
    const newErrors: FormErrors = {};
    let isValid = true;

    // Validate required fields
    const requiredFields = [
      'first_name', 'last_name', 'email', 'phone_number', 
      'password', 'confirm_password', 'date_of_birth', 'gender',
      'street', 'city', 'state', 'zip'
    ];

    requiredFields.forEach(field => {
      const error = validateField(field, formData[field as keyof FormData]);
      if (error) {
        newErrors[field] = error;
        isValid = false;
      }
    });

    // Validate optional fields if they have values
    const optionalFields = ['emergency_phone', 'emergency_name', 'emergency_relationship'];
    optionalFields.forEach(field => {
      if (formData[field as keyof FormData].trim()) {
        const error = validateField(field, formData[field as keyof FormData]);
        if (error) {
          newErrors[field] = error;
          isValid = false;
        }
      }
    });

    setErrors(newErrors);
    return isValid;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }

    setIsLoading(true);

    try {
      // Simulate API call
      await new Promise(resolve => setTimeout(resolve, 2000));
      
      // Mock successful registration
      const userData = {
        id: '1',
        name: `${formData.first_name} ${formData.last_name}`,
        email: formData.email,
        role: 'patient'
      };

      login(formData.email, formData.password, 'patient');
      navigate('/patient/dashboard');
    } catch (error) {
      console.error('Registration failed:', error);
      setErrors(prev => ({
        ...prev,
        submit: 'Registration failed. Please try again.'
      }));
    } finally {
      setIsLoading(false);
    }
  };

  const isFormValid = () => {
    const requiredFields = [
      'first_name', 'last_name', 'email', 'phone_number', 
      'password', 'confirm_password', 'date_of_birth', 'gender',
      'street', 'city', 'state', 'zip'
    ];

    const allRequiredFilled = requiredFields.every(field => 
      formData[field as keyof FormData].trim() !== ''
    );

    const passwordsMatch = formData.password === formData.confirm_password;
    const passwordsFilled = formData.password.trim() !== '' && formData.confirm_password.trim() !== '';

    return allRequiredFilled && passwordsMatch && passwordsFilled;
  };

  return (
    <div className="patient-registration-container">
      <div className="patient-registration-card">
        <div className="patient-registration-header">
          <div className="logo-section">
            <div className="logo-icon">🏥</div>
            <div className="logo-text">Health First</div>
          </div>
          <h1>Patient Registration</h1>
          <p>Create your patient account to access health services</p>
        </div>

        <form className="patient-registration-form" onSubmit={handleSubmit}>
          {/* Personal Information Section */}
          <div className="form-section">
            <h3>Personal Information</h3>
            <div className="form-grid">
              <div className="form-row">
                <label htmlFor="first_name">First Name *</label>
                <input
                  type="text"
                  id="first_name"
                  name="first_name"
                  value={formData.first_name}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.first_name ? 'error' : ''}
                  placeholder="Enter your first name"
                />
                {errors.first_name && <span className="error-message">{errors.first_name}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="last_name">Last Name *</label>
                <input
                  type="text"
                  id="last_name"
                  name="last_name"
                  value={formData.last_name}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.last_name ? 'error' : ''}
                  placeholder="Enter your last name"
                />
                {errors.last_name && <span className="error-message">{errors.last_name}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="email">Email Address *</label>
                <input
                  type="email"
                  id="email"
                  name="email"
                  value={formData.email}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.email ? 'error' : ''}
                  placeholder="Enter your email address"
                />
                {errors.email && <span className="error-message">{errors.email}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="phone_number">Phone Number *</label>
                <input
                  type="tel"
                  id="phone_number"
                  name="phone_number"
                  value={formData.phone_number}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.phone_number ? 'error' : ''}
                  placeholder="(555) 123-4567"
                />
                {errors.phone_number && <span className="error-message">{errors.phone_number}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="date_of_birth">Date of Birth *</label>
                <input
                  type="date"
                  id="date_of_birth"
                  name="date_of_birth"
                  value={formData.date_of_birth}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.date_of_birth ? 'error' : ''}
                  max={new Date().toISOString().split('T')[0]}
                />
                {errors.date_of_birth && <span className="error-message">{errors.date_of_birth}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="gender">Gender *</label>
                <select
                  id="gender"
                  name="gender"
                  value={formData.gender}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.gender ? 'error' : ''}
                >
                  <option value="">Select gender</option>
                  <option value="male">Male</option>
                  <option value="female">Female</option>
                  <option value="other">Other</option>
                  <option value="prefer_not_to_say">Prefer not to say</option>
                </select>
                {errors.gender && <span className="error-message">{errors.gender}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="password">Password *</label>
                <div className="password-input-wrapper">
                  <input
                    type={showPassword ? 'text' : 'password'}
                    id="password"
                    name="password"
                    value={formData.password}
                    onChange={handleInputChange}
                    onBlur={handleBlur}
                    className={errors.password ? 'error' : ''}
                    placeholder="Enter your password"
                  />
                  <button
                    type="button"
                    className="password-toggle"
                    onClick={() => setShowPassword(!showPassword)}
                  >
                    {showPassword ? '👁️' : '👁️‍🗨️'}
                  </button>
                </div>
                {formData.password && (
                  <div className={`password-strength strength-${passwordStrength.score}`}>
                    <span>Strength: {passwordStrength.feedback}</span>
                  </div>
                )}
                {errors.password && <span className="error-message">{errors.password}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="confirm_password">Confirm Password *</label>
                <div className="password-input-wrapper">
                  <input
                    type={showConfirmPassword ? 'text' : 'password'}
                    id="confirm_password"
                    name="confirm_password"
                    value={formData.confirm_password}
                    onChange={handleInputChange}
                    onBlur={handleBlur}
                    className={errors.confirm_password ? 'error' : ''}
                    placeholder="Confirm your password"
                  />
                  <button
                    type="button"
                    className="password-toggle"
                    onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                  >
                    {showConfirmPassword ? '👁️' : '👁️‍🗨️'}
                  </button>
                </div>
                {errors.confirm_password && <span className="error-message">{errors.confirm_password}</span>}
              </div>
            </div>
          </div>

          {/* Address Section */}
          <div className="form-section">
            <h3>Address</h3>
            <div className="form-grid">
              <div className="form-row full-width">
                <label htmlFor="street">Street Address *</label>
                <input
                  type="text"
                  id="street"
                  name="street"
                  value={formData.street}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.street ? 'error' : ''}
                  placeholder="Enter your street address"
                />
                {errors.street && <span className="error-message">{errors.street}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="city">City *</label>
                <input
                  type="text"
                  id="city"
                  name="city"
                  value={formData.city}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.city ? 'error' : ''}
                  placeholder="Enter city"
                />
                {errors.city && <span className="error-message">{errors.city}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="state">State *</label>
                <input
                  type="text"
                  id="state"
                  name="state"
                  value={formData.state}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.state ? 'error' : ''}
                  placeholder="Enter state"
                />
                {errors.state && <span className="error-message">{errors.state}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="zip">ZIP Code *</label>
                <input
                  type="text"
                  id="zip"
                  name="zip"
                  value={formData.zip}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.zip ? 'error' : ''}
                  placeholder="12345"
                />
                {errors.zip && <span className="error-message">{errors.zip}</span>}
              </div>
            </div>
          </div>

          {/* Emergency Contact Section */}
          <div className="form-section">
            <h3>Emergency Contact (Optional)</h3>
            <div className="form-grid">
              <div className="form-row">
                <label htmlFor="emergency_name">Contact Name</label>
                <input
                  type="text"
                  id="emergency_name"
                  name="emergency_name"
                  value={formData.emergency_name}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.emergency_name ? 'error' : ''}
                  placeholder="Enter emergency contact name"
                />
                {errors.emergency_name && <span className="error-message">{errors.emergency_name}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="emergency_phone">Contact Phone</label>
                <input
                  type="tel"
                  id="emergency_phone"
                  name="emergency_phone"
                  value={formData.emergency_phone}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.emergency_phone ? 'error' : ''}
                  placeholder="(555) 123-4567"
                />
                {errors.emergency_phone && <span className="error-message">{errors.emergency_phone}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="emergency_relationship">Relationship</label>
                <input
                  type="text"
                  id="emergency_relationship"
                  name="emergency_relationship"
                  value={formData.emergency_relationship}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.emergency_relationship ? 'error' : ''}
                  placeholder="e.g., Spouse, Parent, Friend"
                />
                {errors.emergency_relationship && <span className="error-message">{errors.emergency_relationship}</span>}
              </div>
            </div>
          </div>

          {/* Insurance Information Section */}
          <div className="form-section">
            <h3>Insurance Information (Optional)</h3>
            <div className="form-grid">
              <div className="form-row">
                <label htmlFor="insurance_provider">Insurance Provider</label>
                <input
                  type="text"
                  id="insurance_provider"
                  name="insurance_provider"
                  value={formData.insurance_provider}
                  onChange={handleInputChange}
                  placeholder="Enter insurance provider name"
                />
              </div>

              <div className="form-row">
                <label htmlFor="insurance_policy_number">Policy Number</label>
                <input
                  type="text"
                  id="insurance_policy_number"
                  name="insurance_policy_number"
                  value={formData.insurance_policy_number}
                  onChange={handleInputChange}
                  placeholder="Enter policy number"
                />
              </div>
            </div>
          </div>

          {/* Medical History Section */}
          <div className="form-section">
            <h3>Medical History (Optional)</h3>
            <div className="form-row full-width">
              <label htmlFor="medical_history">Medical Conditions</label>
              <textarea
                id="medical_history"
                name="medical_history"
                value={formData.medical_history}
                onChange={handleInputChange}
                placeholder="Please list any relevant medical conditions, allergies, or medications (optional)"
                rows={4}
              />
              <small className="form-hint">
                This information helps healthcare providers provide better care. All information is kept confidential.
              </small>
            </div>
          </div>

          {errors.submit && <div className="error-message submit-error">{errors.submit}</div>}

          <button
            type="submit"
            className="registration-button"
            disabled={!isFormValid() || isLoading}
          >
            {isLoading ? (
              <div className="loading-spinner">
                <div className="spinner"></div>
                Creating Account...
              </div>
            ) : (
              'Create Account'
            )}
          </button>
        </form>

        <div className="patient-registration-footer">
          <p>Already have an account? <a href="/patient/login">Sign In</a></p>
          <p><a href="/">Back to Portal Selection</a></p>
        </div>
      </div>
    </div>
  );
};

export default PatientRegistration; 