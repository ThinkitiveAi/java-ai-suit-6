const jwt = require('jsonwebtoken');
const config = require('../config/config');

/**
 * Generate a JWT token
 * @param {Object} payload - Data to encode in the token
 * @param {string} expiresIn - Token expiration time
 * @returns {string} - Generated JWT token
 */
const generateToken = (payload, expiresIn = config.JWT_EXPIRES_IN) => {
  try {
    const token = jwt.sign(payload, config.JWT_SECRET, {
      expiresIn,
      issuer: 'provider-registration-api',
      audience: 'healthcare-providers'
    });
    return token;
  } catch (error) {
    throw new Error('Error generating token: ' + error.message);
  }
};

/**
 * Verify a JWT token
 * @param {string} token - JWT token to verify
 * @returns {Object} - Decoded token payload
 */
const verifyToken = (token) => {
  try {
    const decoded = jwt.verify(token, config.JWT_SECRET, {
      issuer: 'provider-registration-api',
      audience: 'healthcare-providers'
    });
    return decoded;
  } catch (error) {
    if (error.name === 'TokenExpiredError') {
      throw new Error('Token has expired');
    } else if (error.name === 'JsonWebTokenError') {
      throw new Error('Invalid token');
    } else {
      throw new Error('Token verification failed: ' + error.message);
    }
  }
};

/**
 * Generate an email verification token
 * @param {string} providerId - Provider ID
 * @param {string} email - Provider email
 * @returns {string} - Email verification token
 */
const generateEmailVerificationToken = (providerId, email) => {
  const payload = {
    providerId,
    email,
    type: 'email_verification'
  };
  
  return generateToken(payload, '24h');
};

/**
 * Generate an access token for a provider
 * @param {Object} provider - Provider object
 * @returns {string} - Access token
 */
const generateAccessToken = (provider) => {
  const payload = {
    providerId: provider._id,
    email: provider.email,
    verificationStatus: provider.verification_status,
    type: 'access'
  };
  
  return generateToken(payload, config.JWT_EXPIRES_IN);
};

module.exports = {
  generateToken,
  verifyToken,
  generateEmailVerificationToken,
  generateAccessToken
};