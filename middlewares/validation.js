const { body, validationResult } = require('express-validator');
const { validatePasswordStrength } = require('../utils/passwordUtils');

/**
 * Validation rules for provider registration
 */
const validateProviderRegistration = [
  // First name validation
  body('first_name')
    .trim()
    .notEmpty()
    .withMessage('First name is required')
    .isLength({ min: 2, max: 50 })
    .withMessage('First name must be between 2 and 50 characters')
    .matches(/^[a-zA-Z\s'-]+$/)
    .withMessage('First name can only contain letters, spaces, hyphens, and apostrophes'),

  // Last name validation
  body('last_name')
    .trim()
    .notEmpty()
    .withMessage('Last name is required')
    .isLength({ min: 2, max: 50 })
    .withMessage('Last name must be between 2 and 50 characters')
    .matches(/^[a-zA-Z\s'-]+$/)
    .withMessage('Last name can only contain letters, spaces, hyphens, and apostrophes'),

  // Email validation
  body('email')
    .trim()
    .normalizeEmail()
    .notEmpty()
    .withMessage('Email is required')
    .isEmail()
    .withMessage('Please provide a valid email address'),

  // Phone number validation
  body('phone_number')
    .trim()
    .notEmpty()
    .withMessage('Phone number is required')
    .isMobilePhone('any', { strictMode: false })
    .withMessage('Please provide a valid phone number'),

  // Password validation
  body('password')
    .notEmpty()
    .withMessage('Password is required')
    .custom((value) => {
      const validation = validatePasswordStrength(value);
      if (!validation.isValid) {
        throw new Error(validation.errors.join('. '));
      }
      return true;
    }),

  // Confirm password validation
  body('confirm_password')
    .notEmpty()
    .withMessage('Password confirmation is required')
    .custom((value, { req }) => {
      if (value !== req.body.password) {
        throw new Error('Password confirmation does not match password');
      }
      return true;
    }),

  // Specialization validation
  body('specialization')
    .trim()
    .notEmpty()
    .withMessage('Specialization is required')
    .isLength({ min: 3, max: 100 })
    .withMessage('Specialization must be between 3 and 100 characters'),

  // License number validation
  body('license_number')
    .trim()
    .notEmpty()
    .withMessage('License number is required')
    .matches(/^[A-Z0-9]+$/i)
    .withMessage('License number must be alphanumeric')
    .isLength({ min: 5, max: 20 })
    .withMessage('License number must be between 5 and 20 characters'),

  // Years of experience validation
  body('years_of_experience')
    .isInt({ min: 0, max: 50 })
    .withMessage('Years of experience must be a number between 0 and 50'),

  // Clinic address validation
  body('clinic_address.street')
    .trim()
    .notEmpty()
    .withMessage('Street address is required')
    .isLength({ max: 200 })
    .withMessage('Street address cannot exceed 200 characters'),

  body('clinic_address.city')
    .trim()
    .notEmpty()
    .withMessage('City is required')
    .isLength({ max: 100 })
    .withMessage('City cannot exceed 100 characters'),

  body('clinic_address.state')
    .trim()
    .notEmpty()
    .withMessage('State is required')
    .isLength({ max: 50 })
    .withMessage('State cannot exceed 50 characters'),

  body('clinic_address.zip')
    .trim()
    .notEmpty()
    .withMessage('ZIP code is required')
    .matches(/^\d{5}(-\d{4})?$/)
    .withMessage('Please provide a valid ZIP code (5 digits or 5+4 format)')
];

/**
 * Middleware to handle validation results
 */
const handleValidationErrors = (req, res, next) => {
  const errors = validationResult(req);
  
  if (!errors.isEmpty()) {
    const formattedErrors = errors.array().map(error => ({
      field: error.path || error.param,
      message: error.msg,
      value: error.value
    }));

    return res.status(400).json({
      success: false,
      message: 'Validation failed',
      errors: formattedErrors
    });
  }
  
  next();
};

/**
 * Validation rules for email verification
 */
const validateEmailVerification = [
  body('token')
    .notEmpty()
    .withMessage('Verification token is required')
    .isJWT()
    .withMessage('Invalid token format')
];

/**
 * Sanitize provider registration data
 */
const sanitizeProviderData = (req, res, next) => {
  const { body } = req;
  
  // Sanitize string fields
  const stringFields = [
    'first_name', 'last_name', 'email', 'phone_number', 
    'specialization', 'license_number'
  ];
  
  stringFields.forEach(field => {
    if (body[field]) {
      body[field] = body[field].toString().trim();
    }
  });

  // Sanitize clinic address
  if (body.clinic_address) {
    const addressFields = ['street', 'city', 'state', 'zip'];
    addressFields.forEach(field => {
      if (body.clinic_address[field]) {
        body.clinic_address[field] = body.clinic_address[field].toString().trim();
      }
    });
  }

  // Convert license number to uppercase
  if (body.license_number) {
    body.license_number = body.license_number.toUpperCase();
  }

  // Convert email to lowercase
  if (body.email) {
    body.email = body.email.toLowerCase();
  }

  // Ensure years of experience is a number
  if (body.years_of_experience) {
    body.years_of_experience = parseInt(body.years_of_experience, 10);
  }

  next();
};

module.exports = {
  validateProviderRegistration,
  validateEmailVerification,
  handleValidationErrors,
  sanitizeProviderData
};