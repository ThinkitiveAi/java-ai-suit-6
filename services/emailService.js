const nodemailer = require('nodemailer');
const config = require('../config/config');
const { generateEmailVerificationToken } = require('../utils/tokenUtils');

/**
 * Create email transporter
 */
const createTransporter = () => {
  return nodemailer.createTransporter({
    host: config.EMAIL.HOST,
    port: config.EMAIL.PORT,
    secure: config.EMAIL.SECURE,
    auth: {
      user: config.EMAIL.USER,
      pass: config.EMAIL.PASS
    },
    tls: {
      rejectUnauthorized: false
    }
  });
};

/**
 * Send verification email to provider
 * @param {Object} provider - Provider object
 * @returns {Promise<Object>} - Email send result
 */
const sendVerificationEmail = async (provider) => {
  try {
    const transporter = createTransporter();
    
    // Generate verification token
    const verificationToken = generateEmailVerificationToken(provider._id, provider.email);
    
    // Create verification URL
    const verificationUrl = `${process.env.FRONTEND_URL || 'http://localhost:3000'}/verify-email?token=${verificationToken}`;
    
    const mailOptions = {
      from: {
        name: 'Healthcare Provider Registration',
        address: config.EMAIL.FROM
      },
      to: provider.email,
      subject: 'Verify Your Healthcare Provider Account',
      html: generateVerificationEmailTemplate(provider, verificationUrl),
      text: generateVerificationEmailText(provider, verificationUrl)
    };

    const result = await transporter.sendMail(mailOptions);
    
    return {
      success: true,
      messageId: result.messageId,
      verificationToken,
      message: 'Verification email sent successfully'
    };
  } catch (error) {
    console.error('Error sending verification email:', error);
    throw new Error('Failed to send verification email: ' + error.message);
  }
};

/**
 * Generate HTML template for verification email
 */
const generateVerificationEmailTemplate = (provider, verificationUrl) => {
  return `
    <!DOCTYPE html>
    <html>
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Verify Your Account</title>
        <style>
            body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
            .container { max-width: 600px; margin: 0 auto; padding: 20px; }
            .header { background: #007bff; color: white; padding: 20px; text-align: center; }
            .content { padding: 30px; background: #f9f9f9; }
            .button { display: inline-block; padding: 12px 24px; background: #007bff; color: white; text-decoration: none; border-radius: 5px; margin: 20px 0; }
            .footer { padding: 20px; text-align: center; font-size: 12px; color: #666; }
        </style>
    </head>
    <body>
        <div class="container">
            <div class="header">
                <h1>Welcome to Our Healthcare Network</h1>
            </div>
            <div class="content">
                <h2>Hi Dr. ${provider.first_name} ${provider.last_name},</h2>
                <p>Thank you for registering as a healthcare provider with us!</p>
                <p>To complete your registration and activate your account, please verify your email address by clicking the button below:</p>
                <div style="text-align: center;">
                    <a href="${verificationUrl}" class="button">Verify Email Address</a>
                </div>
                <p>If the button doesn't work, you can also copy and paste this link into your browser:</p>
                <p style="word-break: break-all; color: #007bff;">${verificationUrl}</p>
                <p><strong>Important:</strong> This verification link will expire in 24 hours for security reasons.</p>
                <div style="background: #e9ecef; padding: 15px; border-radius: 5px; margin: 20px 0;">
                    <h3>Your Registration Details:</h3>
                    <p><strong>Name:</strong> Dr. ${provider.first_name} ${provider.last_name}</p>
                    <p><strong>Email:</strong> ${provider.email}</p>
                    <p><strong>Specialization:</strong> ${provider.specialization}</p>
                    <p><strong>License Number:</strong> ${provider.license_number}</p>
                </div>
                <p>If you didn't create this account, please ignore this email or contact our support team.</p>
            </div>
            <div class="footer">
                <p>© 2024 Healthcare Provider Registration System. All rights reserved.</p>
                <p>This is an automated message, please do not reply to this email.</p>
            </div>
        </div>
    </body>
    </html>
  `;
};

/**
 * Generate text template for verification email
 */
const generateVerificationEmailText = (provider, verificationUrl) => {
  return `
    Welcome to Our Healthcare Network!
    
    Hi Dr. ${provider.first_name} ${provider.last_name},
    
    Thank you for registering as a healthcare provider with us!
    
    To complete your registration and activate your account, please verify your email address by visiting this link:
    ${verificationUrl}
    
    Your Registration Details:
    - Name: Dr. ${provider.first_name} ${provider.last_name}
    - Email: ${provider.email}
    - Specialization: ${provider.specialization}
    - License Number: ${provider.license_number}
    
    Important: This verification link will expire in 24 hours for security reasons.
    
    If you didn't create this account, please ignore this email or contact our support team.
    
    © 2024 Healthcare Provider Registration System. All rights reserved.
    This is an automated message, please do not reply to this email.
  `;
};

/**
 * Test email configuration
 */
const testEmailConfiguration = async () => {
  try {
    const transporter = createTransporter();
    await transporter.verify();
    console.log('Email configuration is valid');
    return true;
  } catch (error) {
    console.error('Email configuration error:', error);
    return false;
  }
};

module.exports = {
  sendVerificationEmail,
  testEmailConfiguration
};