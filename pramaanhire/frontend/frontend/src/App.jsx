import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Login from './pages/Login';
import Signup from './pages/Signup';
import HrLayout from './components/HrLayout';
import HrDashboard from './pages/hr/HrDashboard';
import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';

// Placeholder components
const CreateJob = () => <div className="text-2xl font-bold">Create Job Form (Coming Soon)</div>;
const JobDetails = () => <div className="text-2xl font-bold">Job Details & Applications (Coming Soon)</div>;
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
            <Route path="create-job" element={<CreateJob />} />
            <Route path="jobs/:jobId" element={<JobDetails />} />
          </Route>

          {/* Candidate Routes */}
          <Route path="/candidate/dashboard" element={<CandidateDashboard />} />
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;
