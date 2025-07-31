import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './ProviderRegistration.css';

interface FormData {
  // Personal Information
  first_name: string;
  last_name: string;
  email: string;
  phone_number: string;
  password: string;
  confirm_password: string;
  
  // Professional Information
  specialization: string;
  license_number: string;
  years_of_experience: string;
  
  // Clinic Address
  street: string;
  city: string;
  state: string;
  zip: string;
}

interface FormErrors {
  [key: string]: string;
}

const ProviderRegistration: React.FC = () => {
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
    specialization: '',
    license_number: '',
    years_of_experience: '',
    street: '',
    city: '',
    state: '',
    zip: ''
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

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    let formattedValue = value;

    // Apply input masking
    if (name === 'phone_number') {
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

      case 'specialization':
        if (!value.trim()) return 'Specialization is required';
        if (value.length < 3) return 'Specialization must be at least 3 characters';
        if (value.length > 100) return 'Specialization must be less than 100 characters';
        break;

      case 'license_number':
        if (!value.trim()) return 'License number is required';
        const licenseRegex = /^[A-Za-z0-9]+$/;
        if (!licenseRegex.test(value)) return 'License number must be alphanumeric';
        break;

      case 'years_of_experience':
        if (!value) return 'Years of experience is required';
        const years = parseInt(value);
        if (isNaN(years) || years < 0 || years > 50) return 'Years of experience must be between 0 and 50';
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
    }
    return '';
  };

  const handleBlur = (e: React.FocusEvent<HTMLInputElement | HTMLSelectElement>) => {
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

    Object.keys(formData).forEach(key => {
      const error = validateField(key, formData[key as keyof FormData]);
      if (error) {
        newErrors[key] = error;
        isValid = false;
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
        role: 'provider'
      };

      login(formData.email, formData.password, 'provider');
      navigate('/provider/dashboard');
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
    // Check if all required fields are filled
    const allFieldsFilled = Object.values(formData).every(value => value.trim() !== '');
    
    // Check if passwords match
    const passwordsMatch = formData.password === formData.confirm_password;
    
    // Check if passwords are not empty
    const passwordsFilled = formData.password.trim() !== '' && formData.confirm_password.trim() !== '';
    
    return allFieldsFilled && passwordsMatch && passwordsFilled;
  };

  return (
    <div className="provider-registration-container">
      <div className="provider-registration-card">
        <div className="provider-registration-header">
          <div className="logo-section">
            <div className="logo-icon">🏥</div>
            <div className="logo-text">Health First</div>
          </div>
          <h1>Provider Registration</h1>
          <p>Create your healthcare provider account</p>
        </div>

        <form className="provider-registration-form" onSubmit={handleSubmit}>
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

          {/* Professional Information Section */}
          <div className="form-section">
            <h3>Professional Information</h3>
            <div className="form-grid">
              <div className="form-row">
                <label htmlFor="specialization">Specialization *</label>
                <input
                  type="text"
                  id="specialization"
                  name="specialization"
                  value={formData.specialization}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.specialization ? 'error' : ''}
                  placeholder="e.g., Cardiology, Pediatrics, etc."
                />
                {errors.specialization && <span className="error-message">{errors.specialization}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="license_number">License Number *</label>
                <input
                  type="text"
                  id="license_number"
                  name="license_number"
                  value={formData.license_number}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.license_number ? 'error' : ''}
                  placeholder="Enter your license number"
                />
                {errors.license_number && <span className="error-message">{errors.license_number}</span>}
              </div>

              <div className="form-row">
                <label htmlFor="years_of_experience">Years of Experience *</label>
                <input
                  type="number"
                  id="years_of_experience"
                  name="years_of_experience"
                  value={formData.years_of_experience}
                  onChange={handleInputChange}
                  onBlur={handleBlur}
                  className={errors.years_of_experience ? 'error' : ''}
                  placeholder="0"
                  min="0"
                  max="50"
                />
                {errors.years_of_experience && <span className="error-message">{errors.years_of_experience}</span>}
              </div>
            </div>
          </div>

          {/* Clinic Address Section */}
          <div className="form-section">
            <h3>Clinic Address</h3>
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
                  placeholder="Enter your clinic street address"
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

          {errors.submit && <div className="error-message submit-error">{errors.submit}</div>}

          <button
            type="submit"
            className="registration-button"
            disabled={!isFormValid() || isLoading}
            onClick={() => {
              console.log('Form validation:', {
                allFieldsFilled: Object.values(formData).every(value => value.trim() !== ''),
                hasErrors: Object.keys(errors).length > 0,
                passwordsMatch: formData.password === formData.confirm_password,
                errors: errors,
                formData: formData
              });
            }}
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

        <div className="provider-registration-footer">
          <p>Already have an account? <a href="/provider/login">Sign In</a></p>
          <p><a href="/">Back to Portal Selection</a></p>
        </div>
      </div>
    </div>
  );
};

export default ProviderRegistration; 