import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import LessonSkill from './lesson-skill';
import LessonSkillDetail from './lesson-skill-detail';
import LessonSkillUpdate from './lesson-skill-update';
import LessonSkillDeleteDialog from './lesson-skill-delete-dialog';

const LessonSkillRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<LessonSkill />} />
    <Route path="new" element={<LessonSkillUpdate />} />
    <Route path=":id">
      <Route index element={<LessonSkillDetail />} />
      <Route path="edit" element={<LessonSkillUpdate />} />
      <Route path="delete" element={<LessonSkillDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default LessonSkillRoutes;
