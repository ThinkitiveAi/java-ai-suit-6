# Health First EMR - Portal Structure

## Overview

The Health First EMR system now supports two separate portals:

1. **Provider Portal** - For healthcare providers (doctors, nurses, staff)
2. **Patient Portal** - For patients to access their health information

## Portal Selection Flow

### 1. Portal Selection Page (`/`)

- Users land on a portal selection page
- Choose between Provider or Patient portal
- Clean, modern interface with feature highlights

### 2. Provider Portal (`/provider/*`)

- **Login**: `/provider/login` - Provider-specific login interface
- **Dashboard**: `/provider/dashboard` - Main provider dashboard with stats and patient data
- **Patients**: `/provider/patients` - Patient management interface
- **Appointments**: `/provider/appointments` - Appointment scheduling and management
- **Reports**: `/provider/reports` - Analytics and reporting
- **Settings**: `/provider/settings` - Account and system settings

### 3. Patient Portal (`/patient/*`) - Coming Soon

- **Login**: `/patient/login` - Patient-specific login interface
- **Dashboard**: `/patient/dashboard` - Patient dashboard with health information

## Key Features Implemented

### ✅ Provider Portal

- **Modern Dashboard**: Stats cards, recent patients, today's appointments
- **Responsive Design**: Works on all device sizes
- **Professional UI**: Clean, healthcare-focused design
- **Navigation**: Provider-specific navbar with user info
- **Authentication**: Login flow with context management

### ✅ Portal Selection

- **Dual Portal Support**: Clear separation between provider and patient access
- **Feature Highlights**: Shows what each portal offers
- **Responsive Design**: Mobile-friendly interface

### ✅ Routing Structure

- **Clean URLs**: `/provider/*` and `/patient/*` prefixes
- **Conditional Navigation**: Different navbars for different portals
- **Redirects**: Legacy routes redirect to portal selection

## File Structure

```
src/
├── pages/
│   ├── PortalSelection.tsx          # Portal selection page
│   ├── provider/
│   │   ├── ProviderLogin.tsx        # Provider login
│   │   ├── ProviderDashboard.tsx    # Provider dashboard
│   │   ├── ProviderPatients.tsx     # Patient management
│   │   ├── ProviderAppointments.tsx # Appointment management
│   │   ├── ProviderReports.tsx      # Analytics & reports
│   │   └── ProviderSettings.tsx     # Settings
│   └── patient/                     # Patient pages (coming soon)
├── components/
│   ├── provider/
│   │   ├── ProviderNavbar.tsx       # Provider-specific navbar
│   │   └── ProviderNavbar.css
│   ├── Navbar.tsx                   # General navbar
│   ├── NavItem.tsx                  # Navigation item component
│   └── Logo.tsx                     # Logo component
├── context/
│   └── AuthContext.tsx              # Authentication context
└── routes/
    └── index.tsx                    # Route configuration
```

## Authentication Flow

1. **Portal Selection** → User chooses portal type
2. **Login** → Portal-specific login interface
3. **Authentication** → Context manages user state
4. **Dashboard** → Portal-specific dashboard with appropriate navigation

## Design System

### Colors

- **Primary**: Blue gradient (#2563eb to #1d4ed8)
- **Success**: Green (#059669)
- **Warning**: Yellow (#92400e)
- **Error**: Red (#dc2626)
- **Neutral**: Gray scale (#1f2937 to #f9fafb)

### Components

- **Cards**: White background with subtle shadows
- **Buttons**: Gradient primary, secondary, and text variants
- **Tables**: Clean, readable data presentation
- **Status Badges**: Color-coded status indicators

## Next Steps

### Provider Portal Enhancements

- [ ] Patient detail pages
- [ ] Appointment calendar view
- [ ] Medical record management
- [ ] Prescription management
- [ ] Billing integration

### Patient Portal Development

- [ ] Patient login interface
- [ ] Patient dashboard
- [ ] Medical record viewing
- [ ] Appointment booking
- [ ] Provider messaging

### General Improvements

- [ ] Advanced authentication (2FA, SSO)
- [ ] Real-time notifications
- [ ] Data visualization charts
- [ ] Mobile app development
- [ ] API integration

## Usage

1. **Start the development server**:

   ```bash
   npm run dev
   ```

2. **Access the application**:
   - Open `http://localhost:5173`
   - Choose your portal (Provider or Patient)
   - Login with dummy credentials
   - Navigate through the interface

## Dummy Data

The application currently uses static dummy data for demonstration:

- **Provider Login**: Any email/password combination works
- **Dashboard Stats**: Mock statistics and patient data
- **Appointments**: Sample appointment data
- **Patients**: Mock patient information

This structure provides a solid foundation for building a comprehensive EMR system with clear separation between provider and patient functionalities.
