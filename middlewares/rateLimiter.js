const rateLimit = require('express-rate-limit');
const config = require('../config/config');

/**
 * Rate limiter for provider registration
 * Limits to 5 registration attempts per IP per hour
 */
const registrationRateLimiter = rateLimit({
  windowMs: config.RATE_LIMIT.WINDOW_MS, // 1 hour
  max: config.RATE_LIMIT.MAX_REQUESTS, // 5 requests per hour
  message: {
    success: false,
    message: 'Too many registration attempts from this IP. Please try again later.',
    retryAfter: Math.ceil(config.RATE_LIMIT.WINDOW_MS / 1000 / 60), // in minutes
  },
  standardHeaders: true,
  legacyHeaders: false,
  
  keyGenerator: (req) => {
    return req.ip || req.connection.remoteAddress;
  },

  handler: (req, res) => {
    const retryAfter = Math.ceil(config.RATE_LIMIT.WINDOW_MS / 1000 / 60);
    
    res.status(429).json({
      success: false,
      message: 'Too many registration attempts from this IP address.',
      error: 'RATE_LIMIT_EXCEEDED',
      retryAfter: `${retryAfter} minutes`,
      limit: config.RATE_LIMIT.MAX_REQUESTS,
      windowMs: config.RATE_LIMIT.WINDOW_MS
    });
  },

  skipSuccessfulRequests: true,
  skipFailedRequests: false
});

/**
 * Rate limiter for email verification requests
 */
const emailVerificationRateLimiter = rateLimit({
  windowMs: 60 * 60 * 1000, // 1 hour
  max: 10, // 10 requests per hour
  message: {
    success: false,
    message: 'Too many email verification attempts from this IP. Please try again later.',
    retryAfter: 60,
  },
  standardHeaders: true,
  legacyHeaders: false,

  keyGenerator: (req) => {
    return req.ip || req.connection.remoteAddress;
  },

  handler: (req, res) => {
    res.status(429).json({
      success: false,
      message: 'Too many email verification attempts from this IP address.',
      error: 'RATE_LIMIT_EXCEEDED',
      retryAfter: '60 minutes',
      limit: 10,
      windowMs: 60 * 60 * 1000
    });
  }
});

module.exports = {
  registrationRateLimiter,
  emailVerificationRateLimiter
};