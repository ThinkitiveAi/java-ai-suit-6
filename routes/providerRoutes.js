const express = require('express');
const providerController = require('../controllers/providerController');
const {
  validateProviderRegistration,
  validateEmailVerification,
  handleValidationErrors,
  sanitizeProviderData
} = require('../middlewares/validation');
const { registrationRateLimiter, emailVerificationRateLimiter } = require('../middlewares/rateLimiter');

const router = express.Router();

/**
 * @swagger
 * components:
 *   schemas:
 *     ProviderRegistrationRequest:
 *       type: object
 *       required:
 *         - first_name
 *         - last_name
 *         - email
 *         - phone_number
 *         - password
 *         - confirm_password
 *         - specialization
 *         - license_number
 *         - years_of_experience
 *         - clinic_address
 *       properties:
 *         first_name:
 *           type: string
 *           example: "John"
 *         last_name:
 *           type: string
 *           example: "Doe"
 *         email:
 *           type: string
 *           format: email
 *           example: "john.doe@clinic.com"
 *         phone_number:
 *           type: string
 *           example: "+1234567890"
 *         password:
 *           type: string
 *           example: "SecurePassword123!"
 *         confirm_password:
 *           type: string
 *           example: "SecurePassword123!"
 *         specialization:
 *           type: string
 *           example: "Cardiology"
 *         license_number:
 *           type: string
 *           example: "MD123456789"
 *         years_of_experience:
 *           type: integer
 *           example: 10
 *         clinic_address:
 *           type: object
 *           properties:
 *             street:
 *               type: string
 *               example: "123 Medical Center Dr"
 *             city:
 *               type: string
 *               example: "New York"
 *             state:
 *               type: string
 *               example: "NY"
 *             zip:
 *               type: string
 *               example: "10001"
 *     
 *     ProviderRegistrationResponse:
 *       type: object
 *       properties:
 *         success:
 *           type: boolean
 *           example: true
 *         message:
 *           type: string
 *           example: "Provider registered successfully. Verification email sent."
 *         data:
 *           type: object
 *           properties:
 *             provider_id:
 *               type: string
 *               format: uuid
 *             email:
 *               type: string
 *               format: email
 *             verification_status:
 *               type: string
 *               enum: [pending, verified, rejected]
 *             created_at:
 *               type: string
 *               format: date-time
 */

/**
 * @swagger
 * /api/v1/provider/register:
 *   post:
 *     summary: Register a new healthcare provider
 *     description: Register a new healthcare provider with email verification
 *     tags: [Provider Registration]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             $ref: '#/components/schemas/ProviderRegistrationRequest'
 *     responses:
 *       201:
 *         description: Provider registered successfully
 *         content:
 *           application/json:
 *             schema:
 *               $ref: '#/components/schemas/ProviderRegistrationResponse'
 *       400:
 *         description: Validation error or provider already exists
 *       429:
 *         description: Too many registration attempts
 *       500:
 *         description: Internal server error
 */
router.post('/register', 
  registrationRateLimiter,
  sanitizeProviderData,
  validateProviderRegistration,
  handleValidationErrors,
  providerController.registerProvider
);

/**
 * @swagger
 * /api/v1/provider/verify-email:
 *   post:
 *     summary: Verify provider email address
 *     description: Verify provider email address using verification token
 *     tags: [Provider Registration]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             required:
 *               - token
 *             properties:
 *               token:
 *                 type: string
 *                 description: Email verification token
 *     responses:
 *       200:
 *         description: Email verified successfully
 *       400:
 *         description: Invalid or expired token
 *       404:
 *         description: Provider not found
 *       429:
 *         description: Too many verification attempts
 */
router.post('/verify-email',
  emailVerificationRateLimiter,
  validateEmailVerification,
  handleValidationErrors,
  providerController.verifyEmail
);

/**
 * @swagger
 * /api/v1/provider/{id}:
 *   get:
 *     summary: Get provider by ID
 *     description: Retrieve provider information by provider ID
 *     tags: [Provider Management]
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: string
 *           format: uuid
 *         description: Provider UUID
 *     responses:
 *       200:
 *         description: Provider found
 *       404:
 *         description: Provider not found
 *       500:
 *         description: Internal server error
 */
router.get('/:id', providerController.getProviderById);

/**
 * @swagger
 * /api/v1/provider:
 *   get:
 *     summary: Get providers list
 *     description: Retrieve paginated list of providers with filtering options
 *     tags: [Provider Management]
 *     parameters:
 *       - in: query
 *         name: page
 *         schema:
 *           type: integer
 *           minimum: 1
 *           default: 1
 *         description: Page number
 *       - in: query
 *         name: limit
 *         schema:
 *           type: integer
 *           minimum: 1
 *           maximum: 100
 *           default: 10
 *         description: Number of items per page
 *       - in: query
 *         name: email
 *         schema:
 *           type: string
 *           format: email
 *         description: Get provider by specific email
 *     responses:
 *       200:
 *         description: Providers list retrieved successfully
 */
router.get('/', (req, res, next) => {
  if (req.query.email) {
    return providerController.getProviderByEmail(req, res, next);
  }
  return providerController.getProviders(req, res, next);
});

/**
 * @swagger
 * /api/v1/provider/health:
 *   get:
 *     summary: Health check
 *     description: Check if the provider service is healthy
 *     tags: [Health]
 *     responses:
 *       200:
 *         description: Service is healthy
 */
router.get('/health', providerController.healthCheck);

module.exports = router;