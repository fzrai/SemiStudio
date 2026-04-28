import { Routes, Route, Navigate } from 'react-router-dom';
import BasicLayout from './layouts/BasicLayout';
import Dashboard from './pages/dashboard';
import EapOverview from './pages/eap';
import FdcOverview from './pages/fdc';
import ApsOverview from './pages/aps';
import ApcOverview from './pages/apc';
import EmmOverview from './pages/emm';
import MmsOverview from './pages/mms';
import SystemSettings from './pages/system';

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<BasicLayout />}>
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<Dashboard />} />
        <Route path="eap" element={<EapOverview />} />
        <Route path="fdc" element={<FdcOverview />} />
        <Route path="aps" element={<ApsOverview />} />
        <Route path="apc" element={<ApcOverview />} />
        <Route path="emm" element={<EmmOverview />} />
        <Route path="mms" element={<MmsOverview />} />
        <Route path="system" element={<SystemSettings />} />
      </Route>
    </Routes>
  );
}
