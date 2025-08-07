const Provider = require('../models/Provider');
const { hashPassword, comparePassword } = require('../utils/passwordUtils');
const { sendVerificationEmail } = require('./emailService');
const { AppError } = require('../middlewares/errorHandler');

/**
 * Register a new provider
 * @param {Object} providerData - Provider registration data
 * @returns {Promise<Object>} - Registration result
 */
const registerProvider = async (providerData) => {
  try {
    // Check if provider already exists
    const existingProviderByEmail = await Provider.findByEmail(providerData.email);
    if (existingProviderByEmail) {
      throw new AppError('An account with this email address already exists', 400, 'EMAIL_EXISTS');
    }

    const existingProviderByPhone = await Provider.findByPhoneNumber(providerData.phone_number);
    if (existingProviderByPhone) {
      throw new AppError('An account with this phone number already exists', 400, 'PHONE_EXISTS');
    }

    const existingProviderByLicense = await Provider.findByLicenseNumber(providerData.license_number);
    if (existingProviderByLicense) {
      throw new AppError('An account with this license number already exists', 400, 'LICENSE_EXISTS');
    }

    // Hash the password
    const hashedPassword = await hashPassword(providerData.password);

    // Create new provider
    const newProvider = new Provider({
      first_name: providerData.first_name,
      last_name: providerData.last_name,
      email: providerData.email,
      phone_number: providerData.phone_number,
      password_hash: hashedPassword,
      specialization: providerData.specialization,
      license_number: providerData.license_number,
      years_of_experience: providerData.years_of_experience,
      clinic_address: providerData.clinic_address,
      license_document_url: providerData.license_document_url
    });

    // Save provider to database
    const savedProvider = await newProvider.save();

    // Send verification email
    try {
      await sendVerificationEmail(savedProvider);
    } catch (emailError) {
      // Log email error but don't fail registration
      console.error('Failed to send verification email:', emailError);
    }

    // Return success response (excluding sensitive data)
    return {
      success: true,
      message: 'Provider registered successfully. Verification email sent.',
      data: {
        provider_id: savedProvider._id,
        email: savedProvider.email,
        verification_status: savedProvider.verification_status,
        created_at: savedProvider.created_at
      }
    };
  } catch (error) {
    if (error instanceof AppError) {
      throw error;
    }
    throw new AppError('Registration failed: ' + error.message, 500, 'REGISTRATION_FAILED');
  }
};

/**
 * Verify provider email
 * @param {string} token - Email verification token
 * @returns {Promise<Object>} - Verification result
 */
const verifyProviderEmail = async (token) => {
  try {
    const { verifyToken } = require('../utils/tokenUtils');
    
    // Verify and decode token
    const decoded = verifyToken(token);
    
    if (decoded.type !== 'email_verification') {
      throw new AppError('Invalid verification token', 400, 'INVALID_TOKEN_TYPE');
    }

    // Find provider
    const provider = await Provider.findById(decoded.providerId);
    if (!provider) {
      throw new AppError('Provider not found', 404, 'PROVIDER_NOT_FOUND');
    }

    if (provider.email !== decoded.email) {
      throw new AppError('Token email mismatch', 400, 'EMAIL_MISMATCH');
    }

    if (provider.verification_status === 'verified') {
      throw new AppError('Email already verified', 400, 'ALREADY_VERIFIED');
    }

    // Update verification status
    provider.verification_status = 'verified';
    await provider.save();

    return {
      success: true,
      message: 'Email verified successfully',
      data: {
        provider_id: provider._id,
        email: provider.email,
        verification_status: provider.verification_status
      }
    };
  } catch (error) {
    if (error instanceof AppError) {
      throw error;
    }
    throw new AppError('Email verification failed: ' + error.message, 500, 'VERIFICATION_FAILED');
  }
};

/**
 * Get provider by ID
 * @param {string} providerId - Provider ID
 * @returns {Promise<Object>} - Provider data
 */
const getProviderById = async (providerId) => {
  try {
    const provider = await Provider.findById(providerId);
    if (!provider) {
      throw new AppError('Provider not found', 404, 'PROVIDER_NOT_FOUND');
    }

    return {
      success: true,
      data: provider.toPublicJSON()
    };
  } catch (error) {
    if (error instanceof AppError) {
      throw error;
    }
    throw new AppError('Failed to fetch provider: ' + error.message, 500, 'FETCH_FAILED');
  }
};

/**
 * Get provider by email
 * @param {string} email - Provider email
 * @returns {Promise<Object>} - Provider data
 */
const getProviderByEmail = async (email) => {
  try {
    const provider = await Provider.findByEmail(email);
    if (!provider) {
      throw new AppError('Provider not found', 404, 'PROVIDER_NOT_FOUND');
    }

    return {
      success: true,
      data: provider.toPublicJSON()
    };
  } catch (error) {
    if (error instanceof AppError) {
      throw error;
    }
    throw new AppError('Failed to fetch provider: ' + error.message, 500, 'FETCH_FAILED');
  }
};

/**
 * Get providers list with pagination and filtering
 * @param {Object} filters - Filter criteria
 * @param {Object} pagination - Pagination options
 * @returns {Promise<Object>} - Providers list
 */
const getProviders = async (filters = {}, pagination = {}) => {
  try {
    const { page = 1, limit = 10, sortBy = 'created_at', sortOrder = 'desc' } = pagination;
    const skip = (page - 1) * limit;

    // Build query
    let query = {};

    if (filters.verification_status) {
      query.verification_status = filters.verification_status;
    }

    if (filters.specialization) {
      query.specialization = { $regex: filters.specialization, $options: 'i' };
    }

    if (filters.is_active !== undefined) {
      query.is_active = filters.is_active;
    }

    if (filters.search) {
      query.$or = [
        { first_name: { $regex: filters.search, $options: 'i' } },
        { last_name: { $regex: filters.search, $options: 'i' } },
        { email: { $regex: filters.search, $options: 'i' } },
        { specialization: { $regex: filters.search, $options: 'i' } }
      ];
    }

    // Sort options
    const sortOptions = {};
    sortOptions[sortBy] = sortOrder === 'desc' ? -1 : 1;

    // Execute query
    const providers = await Provider.find(query)
      .select('-password_hash')
      .sort(sortOptions)
      .skip(skip)
      .limit(limit);

    const total = await Provider.countDocuments(query);
    const totalPages = Math.ceil(total / limit);

    return {
      success: true,
      data: {
        providers,
        pagination: {
          currentPage: page,
          totalPages,
          totalItems: total,
          itemsPerPage: limit,
          hasNextPage: page < totalPages,
          hasPrevPage: page > 1
        }
      }
    };
  } catch (error) {
    throw new AppError('Failed to fetch providers: ' + error.message, 500, 'FETCH_FAILED');
  }
};

module.exports = {
  registerProvider,
  verifyProviderEmail,
  getProviderById,
  getProviderByEmail,
  getProviders
};