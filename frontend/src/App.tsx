import { Route, Routes } from 'react-router-dom';
import { adminPageConfigs, publicPages, type AdminPageConfig } from './data/platformContent';
import { AdminLoginPage } from './pages/admin/AdminLoginPage';
import { AdminOverviewPage } from './pages/admin/AdminOverviewPage';
import { AdminWorkflowPage } from './pages/admin/AdminWorkflowPage';
import { RequireAdmin } from './pages/admin/RequireAdmin';
import { HomePage } from './pages/public/HomePage';
import { NotFoundPage } from './pages/public/NotFoundPage';
import { PublicDataPage } from './pages/public/PublicDataPage';

function ProtectedAdminPage({ config }: { config: AdminPageConfig }) {
  return (
    <RequireAdmin>
      <AdminWorkflowPage config={config} />
    </RequireAdmin>
  );
}

export function App() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/competitions/:competitionId" element={<PublicDataPage config={publicPages.competition} />} />
      <Route path="/teams/:teamId" element={<PublicDataPage config={publicPages.team} />} />
      <Route path="/players/:playerId" element={<PublicDataPage config={publicPages.player} />} />
      <Route path="/matches" element={<PublicDataPage config={publicPages.matches} />} />
      <Route path="/matches/:matchId" element={<PublicDataPage config={publicPages.matchDetail} />} />
      <Route path="/compare" element={<PublicDataPage config={publicPages.comparison} />} />
      <Route path="/insights/bench-impact" element={<PublicDataPage config={publicPages.benchImpact} />} />

      <Route path="/admin/login" element={<AdminLoginPage />} />
      <Route path="/admin" element={<RequireAdmin><AdminOverviewPage /></RequireAdmin>} />
      <Route path="/admin/data-operations" element={<ProtectedAdminPage config={adminPageConfigs.dataOperations} />} />
      <Route path="/admin/ingestion/tasks" element={<ProtectedAdminPage config={adminPageConfigs.ingestionTasks} />} />
      <Route path="/admin/ingestion/runs/:runId" element={<ProtectedAdminPage config={adminPageConfigs.ingestionRunLog} />} />
      <Route path="/admin/reviews" element={<ProtectedAdminPage config={adminPageConfigs.reviews} />} />
      <Route path="/admin/reviews/:reviewId" element={<ProtectedAdminPage config={adminPageConfigs.reviewDetail} />} />
      <Route path="/admin/conflicts" element={<ProtectedAdminPage config={adminPageConfigs.conflicts} />} />
      <Route path="/admin/entities" element={<ProtectedAdminPage config={adminPageConfigs.entities} />} />
      <Route path="/admin/competitions/:competitionId" element={<ProtectedAdminPage config={adminPageConfigs.competitionManagement} />} />
      <Route path="/admin/teams/:teamId" element={<ProtectedAdminPage config={adminPageConfigs.teamEditor} />} />
      <Route path="/admin/players/:playerId" element={<ProtectedAdminPage config={adminPageConfigs.playerEditor} />} />
      <Route path="/admin/matches/:matchId" element={<ProtectedAdminPage config={adminPageConfigs.matchEditor} />} />
      <Route path="/admin/evidence" element={<ProtectedAdminPage config={adminPageConfigs.evidence} />} />
      <Route path="/admin/sources" element={<ProtectedAdminPage config={adminPageConfigs.sources} />} />
      <Route path="/admin/rules" element={<ProtectedAdminPage config={adminPageConfigs.rules} />} />
      <Route path="/admin/publication" element={<ProtectedAdminPage config={adminPageConfigs.publication} />} />
      <Route path="/admin/monitoring" element={<ProtectedAdminPage config={adminPageConfigs.monitoring} />} />
      <Route path="/admin/workflows" element={<ProtectedAdminPage config={adminPageConfigs.workflows} />} />
      <Route path="/admin/audit" element={<ProtectedAdminPage config={adminPageConfigs.audit} />} />
      <Route path="/admin/users" element={<ProtectedAdminPage config={adminPageConfigs.users} />} />
      <Route path="/admin/settings" element={<ProtectedAdminPage config={adminPageConfigs.settings} />} />
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
