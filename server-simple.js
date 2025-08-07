const express = require('express');
const mongoose = require('mongoose');

const app = express();
const PORT = 3000;

// Basic middleware
app.use(express.json());

// MongoDB connection
mongoose.connect('mongodb+srv://abdulkhadarkittur9:isMvVwDp17WGWtIg@cluster0.nl3dh3f.mongodb.net/provider_registration_db?retryWrites=true&w=majority&appName=Cluster0')
.then(() => console.log('✅ Connected to MongoDB Atlas successfully'))
.catch(err => console.error('❌ MongoDB connection error:', err));

// Test routes
app.get('/health', (req, res) => {
  res.json({
    status: 'OK',
    message: 'API is working!',
    database: 'Connected to MongoDB Atlas',
    timestamp: new Date().toISOString()
  });
});

app.post('/api/v1/provider/register', (req, res) => {
  res.status(201).json({
    success: true,
    message: 'Test registration endpoint working!',
    data: {
      note: 'This is a test response',
      receivedData: req.body,
      timestamp: new Date().toISOString()
    }
  });
});

app.get('/api/v1/provider/test', (req, res) => {
  res.json({
    success: true,
    message: 'Provider API endpoints are working!',
    availableEndpoints: [
      'GET /health',
      'POST /api/v1/provider/register',
      'GET /api/v1/provider/test'
    ]
  });
});

app.listen(PORT, () => {
  console.log(`🚀 Server running on http://localhost:${PORT}`);
  console.log(`🧪 Test health: http://localhost:${PORT}/health`);
  console.log(`🧪 Test provider: http://localhost:${PORT}/api/v1/provider/test`);
});