import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Login from './pages/Login';
import Signup from './pages/Signup';
import HrLayout from './components/HrLayout';
import HrDashboard from './pages/hr/HrDashboard';
import CreateJob from './pages/hr/CreateJob';
import JobDetails from './pages/hr/JobDetails';
import ApplicationDetails from './pages/hr/ApplicationDetails';
import MyJobs from './pages/hr/MyJobs';
import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';

// Placeholder for Candidate Dashboard (we will build this next)
const CandidateDashboard = () => <div className="p-10 text-2xl font-bold">Candidate Dashboard (Coming Soon)</div>;

function App() {
  return (
    <AuthProvider>
      <Router>
        <ToastContainer position="top-right" autoClose={3000} />
        <Routes>
          <Route path="/" element={<Navigate to="/login" />} />
          <Route path="/login" element={<Login />} />
          <Route path="/signup" element={<Signup />} />

          {/* HR Routes */}
          <Route path="/hr" element={<HrLayout />}>
            <Route path="dashboard" element={<HrDashboard />} />
            <Route path="jobs" element={<MyJobs />} />
            <Route path="create-job" element={<CreateJob />} />
            <Route path="jobs/:jobId" element={<JobDetails />} />
            <Route path="applications/:applicationId" element={<ApplicationDetails />} />
          </Route>

          {/* Candidate Routes */}
          <Route path="/candidate/dashboard" element={<CandidateDashboard />} />
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;
