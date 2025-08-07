const mongoose = require('mongoose');
const { v4: uuidv4 } = require('uuid');
const validator = require('validator');

/**
 * @swagger
 * components:
 *   schemas:
 *     Provider:
 *       type: object
 *       required:
 *         - first_name
 *         - last_name
 *         - email
 *         - phone_number
 *         - password_hash
 *         - specialization
 *         - license_number
 *         - years_of_experience
 *         - clinic_address
 *       properties:
 *         _id:
 *           type: string
 *           format: uuid
 *           description: Unique provider identifier
 *         first_name:
 *           type: string
 *           minLength: 2
 *           maxLength: 50
 *         last_name:
 *           type: string
 *           minLength: 2
 *           maxLength: 50
 *         email:
 *           type: string
 *           format: email
 *         phone_number:
 *           type: string
 *         specialization:
 *           type: string
 *           minLength: 3
 *           maxLength: 100
 *         license_number:
 *           type: string
 *         years_of_experience:
 *           type: number
 *           minimum: 0
 *           maximum: 50
 *         clinic_address:
 *           type: object
 *           properties:
 *             street:
 *               type: string
 *               maxLength: 200
 *             city:
 *               type: string
 *               maxLength: 100
 *             state:
 *               type: string
 *               maxLength: 50
 *             zip:
 *               type: string
 *         verification_status:
 *           type: string
 *           enum: [pending, verified, rejected]
 *           default: pending
 *         is_active:
 *           type: boolean
 *           default: true
 */

const clinicAddressSchema = new mongoose.Schema({
  street: {
    type: String,
    required: [true, 'Street address is required'],
    trim: true,
    maxlength: [200, 'Street address cannot exceed 200 characters']
  },
  city: {
    type: String,
    required: [true, 'City is required'],
    trim: true,
    maxlength: [100, 'City cannot exceed 100 characters']
  },
  state: {
    type: String,
    required: [true, 'State is required'],
    trim: true,
    maxlength: [50, 'State cannot exceed 50 characters']
  },
  zip: {
    type: String,
    required: [true, 'ZIP code is required'],
    trim: true,
    validate: {
      validator: function(v) {
        return /^\d{5}(-\d{4})?$/.test(v);
      },
      message: 'Please enter a valid ZIP code'
    }
  }
}, { _id: false });

const providerSchema = new mongoose.Schema({
  _id: {
    type: String,
    default: uuidv4,
    validate: {
      validator: function(v) {
        return validator.isUUID(v, 4);
      },
      message: 'Invalid UUID format'
    }
  },
  first_name: {
    type: String,
    required: [true, 'First name is required'],
    trim: true,
    minlength: [2, 'First name must be at least 2 characters'],
    maxlength: [50, 'First name cannot exceed 50 characters'],
    validate: {
      validator: function(v) {
        return /^[a-zA-Z\s'-]+$/.test(v);
      },
      message: 'First name can only contain letters, spaces, hyphens, and apostrophes'
    }
  },
  last_name: {
    type: String,
    required: [true, 'Last name is required'],
    trim: true,
    minlength: [2, 'Last name must be at least 2 characters'],
    maxlength: [50, 'Last name cannot exceed 50 characters'],
    validate: {
      validator: function(v) {
        return /^[a-zA-Z\s'-]+$/.test(v);
      },
      message: 'Last name can only contain letters, spaces, hyphens, and apostrophes'
    }
  },
  email: {
    type: String,
    required: [true, 'Email is required'],
    unique: true,
    lowercase: true,
    trim: true,
    validate: {
      validator: validator.isEmail,
      message: 'Please enter a valid email address'
    }
  },
  phone_number: {
    type: String,
    required: [true, 'Phone number is required'],
    unique: true,
    trim: true,
    validate: {
      validator: function(v) {
        return validator.isMobilePhone(v, 'any', { strictMode: false });
      },
      message: 'Please enter a valid phone number'
    }
  },
  password_hash: {
    type: String,
    required: [true, 'Password is required'],
    minlength: [8, 'Password must be at least 8 characters']
  },
  specialization: {
    type: String,
    required: [true, 'Specialization is required'],
    trim: true,
    minlength: [3, 'Specialization must be at least 3 characters'],
    maxlength: [100, 'Specialization cannot exceed 100 characters']
  },
  license_number: {
    type: String,
    required: [true, 'License number is required'],
    unique: true,
    trim: true,
    uppercase: true,
    validate: {
      validator: function(v) {
        return /^[A-Z0-9]+$/.test(v);
      },
      message: 'License number must be alphanumeric'
    }
  },
  years_of_experience: {
    type: Number,
    required: [true, 'Years of experience is required'],
    min: [0, 'Years of experience cannot be negative'],
    max: [50, 'Years of experience cannot exceed 50'],
    validate: {
      validator: Number.isInteger,
      message: 'Years of experience must be a whole number'
    }
  },
  clinic_address: {
    type: clinicAddressSchema,
    required: [true, 'Clinic address is required']
  },
  verification_status: {
    type: String,
    enum: {
      values: ['pending', 'verified', 'rejected'],
      message: 'Verification status must be pending, verified, or rejected'
    },
    default: 'pending'
  },
  license_document_url: {
    type: String,
    trim: true,
    validate: {
      validator: function(v) {
        return !v || validator.isURL(v);
      },
      message: 'Please enter a valid URL for license document'
    }
  },
  is_active: {
    type: Boolean,
    default: true
  }
}, {
  timestamps: { createdAt: 'created_at', updatedAt: 'updated_at' },
  toJSON: { getters: true },
  toObject: { getters: true }
});

// Indexes for performance
providerSchema.index({ email: 1 });
providerSchema.index({ phone_number: 1 });
providerSchema.index({ license_number: 1 });
providerSchema.index({ verification_status: 1 });
providerSchema.index({ created_at: -1 });

// Virtual for full name
providerSchema.virtual('full_name').get(function() {
  return `${this.first_name} ${this.last_name}`;
});

// Method to get public provider data
providerSchema.methods.toPublicJSON = function() {
  const provider = this.toObject();
  delete provider.password_hash;
  return provider;
};

// Static methods
providerSchema.statics.findByEmail = function(email) {
  return this.findOne({ email: email.toLowerCase().trim() });
};

providerSchema.statics.findByPhoneNumber = function(phoneNumber) {
  return this.findOne({ phone_number: phoneNumber.trim() });
};

providerSchema.statics.findByLicenseNumber = function(licenseNumber) {
  return this.findOne({ license_number: licenseNumber.toUpperCase().trim() });
};

module.exports = mongoose.model('Provider', providerSchema);