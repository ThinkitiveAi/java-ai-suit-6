const providerService = require('../services/providerService');
const { catchAsync } = require('../middlewares/errorHandler');

/**
 * Register a new provider
 */
const registerProvider = catchAsync(async (req, res) => {
  const result = await providerService.registerProvider(req.body);
  res.status(201).json(result);
});

/**
 * Verify provider email
 */
const verifyEmail = catchAsync(async (req, res) => {
  const { token } = req.body;
  const result = await providerService.verifyProviderEmail(token);
  res.status(200).json(result);
});

/**
 * Get provider by ID
 */
const getProviderById = catchAsync(async (req, res) => {
  const { id } = req.params;
  const result = await providerService.getProviderById(id);
  res.status(200).json(result);
});

/**
 * Get provider by email
 */
const getProviderByEmail = catchAsync(async (req, res) => {
  const { email } = req.query;
  const result = await providerService.getProviderByEmail(email);
  res.status(200).json(result);
});

/**
 * Get providers list with pagination and filtering
 */
const getProviders = catchAsync(async (req, res) => {
  const {
    page = 1,
    limit = 10,
    sortBy = 'created_at',
    sortOrder = 'desc',
    verification_status,
    specialization,
    is_active,
    search
  } = req.query;

  const filters = {};
  if (verification_status) filters.verification_status = verification_status;
  if (specialization) filters.specialization = specialization;
  if (is_active !== undefined) filters.is_active = is_active === 'true';
  if (search) filters.search = search;

  const pagination = {
    page: parseInt(page),
    limit: parseInt(limit),
    sortBy,
    sortOrder
  };

  const result = await providerService.getProviders(filters, pagination);
  res.status(200).json(result);
});

/**
 * Health check for provider endpoints
 */
const healthCheck = catchAsync(async (req, res) => {
  res.status(200).json({
    success: true,
    message: 'Provider service is healthy',
    timestamp: new Date().toISOString(),
    service: 'provider-registration-api'
  });
});

module.exports = {
  registerProvider,
  verifyEmail,
  getProviderById,
  getProviderByEmail,
  getProviders,
  healthCheck
};